// Package paidworkconnect verifies calls from Paidwork Connect and the Paidwork offerwall, and builds links.
package paidworkconnect

import (
	"crypto/hmac"
	"crypto/sha256"
	"encoding/hex"
	"encoding/json"
	"errors"
	"fmt"
	"regexp"
	"strconv"
	"time"
)

// SignatureHeader is the HTTP header with the signature of a call.
const SignatureHeader = "Paidwork-Signature"

// Tolerance is how old a call may be.
const Tolerance = 5 * time.Minute

// ErrInvalidCall means that the call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing.
var ErrInvalidCall = errors.New("paidworkconnect: invalid call")

// Call says what happened to one person of your app.
type Call struct {
	// Event of Connect is connected, active or disconnected. Of the offerwall: reward (add the coins) or reversal
	// (take them back). Of both: test. New names may be added: ignore the ones you do not know.
	Event string
	// Player is your own ID of the person, as you put it in the link.
	Player string
	App    string
	Time   string

	// The fields below are empty in Connect calls.

	// ID is the number of the call, the same when it is repeated. Give coins once per ID.
	ID string
	// Coins is how much of your currency, never negative, also in a reversal. With real money: cents.
	Coins int64
	// Currency is the name of your currency, or USD with real money.
	Currency string
	// Offer is the name of the offer.
	Offer string
	// OfferID is the same as in the API. Empty for surveys.
	OfferID string
	// Kind is game, survey or task; test for Send a test.
	Kind string
	// YourShareUSD is what you earned on this offer in US dollars, before the coins for the person, for example "1.400".
	YourShareUSD string
	// Country of the person as two letters.
	Country string
	// Amount is set with real money: what the person gets in US dollars, for example "0.98".
	Amount string
	// Reverses is set in a reversal: the ID of the reward that is taken back.
	Reverses string
	// Test is true only in test calls.
	Test bool
}

var (
	signatureRe = regexp.MustCompile(`\At=([0-9]{1,12}),v1=([a-f0-9]{64})\z`)
	appRe       = regexp.MustCompile(`\A[a-z0-9-]{2,40}\z`)
	playerRe    = regexp.MustCompile(`\A[A-Za-z0-9_.:-]{1,100}\z`)
)

// VerifyCall checks a call. The body is the raw request body, the signature is the value of SignatureHeader.
func VerifyCall(body []byte, signature, secret string) (Call, error) {
	return VerifyCallAt(body, signature, secret, time.Now())
}

// VerifyCallAt is VerifyCall with the clock given, for tests.
func VerifyCallAt(body []byte, signature, secret string, now time.Time) (Call, error) {
	if secret == "" {
		return Call{}, errors.New("paidworkconnect: secret is empty")
	}
	m := signatureRe.FindStringSubmatch(signature)
	if m == nil {
		return Call{}, fmt.Errorf("%w: missing or malformed signature", ErrInvalidCall)
	}
	sent, err := strconv.ParseInt(m[1], 10, 64)
	age := now.Unix() - sent
	if limit := int64(Tolerance / time.Second); err != nil || age > limit || age < -limit {
		return Call{}, fmt.Errorf("%w: too old", ErrInvalidCall)
	}
	mac := hmac.New(sha256.New, []byte(secret))
	mac.Write([]byte(m[1] + "."))
	mac.Write(body)
	given, err := hex.DecodeString(m[2])
	if err != nil || !hmac.Equal(mac.Sum(nil), given) {
		return Call{}, fmt.Errorf("%w: wrong signature", ErrInvalidCall)
	}
	var d struct {
		Event  *string `json:"event"`
		Player *string `json:"player"`
		App    *string `json:"app"`
		Time   *string `json:"time"`

		ID           string `json:"id"`
		Coins        *int64 `json:"coins"`
		Currency     string `json:"currency"`
		Offer        string `json:"offer"`
		OfferID      string `json:"offer_id"`
		Kind         string `json:"kind"`
		YourShareUSD string `json:"your_share_usd"`
		Country      string `json:"country"`
		Amount       string `json:"amount"`
		Reverses     string `json:"reverses"`
		Test         bool   `json:"test"`
	}
	if err := json.Unmarshal(body, &d); err != nil || d.Event == nil || d.Player == nil || d.App == nil || d.Time == nil {
		return Call{}, fmt.Errorf("%w: unexpected content", ErrInvalidCall)
	}
	c := Call{
		Event: *d.Event, Player: *d.Player, App: *d.App, Time: *d.Time,
		ID: d.ID, Currency: d.Currency, Offer: d.Offer, OfferID: d.OfferID, Kind: d.Kind, YourShareUSD: d.YourShareUSD,
		Country: d.Country, Amount: d.Amount, Reverses: d.Reverses, Test: d.Test || *d.Event == "test",
	}
	if d.Coins != nil {
		c.Coins = *d.Coins
	}
	// Coins without their number or their amount cannot be given once.
	if c.Coins < 0 || ((c.Event == "reward" || c.Event == "reversal") && (c.ID == "" || d.Coins == nil)) {
		return Call{}, fmt.Errorf("%w: unexpected content", ErrInvalidCall)
	}
	return c, nil
}

// Link returns the address of the connect page. The player is your own ID of the person, never a name or an email.
func Link(app, player string) (string, error) {
	return link("connect", app, player)
}

// OfferwallLink returns the address of your offerwall. For an iframe on your website add &in=frame.
func OfferwallLink(app, player string) (string, error) {
	return link("wall", app, player)
}

func link(page, app, player string) (string, error) {
	if !appRe.MatchString(app) {
		return "", errors.New(`paidworkconnect: app: copy it from your link, for example "blockfox"`)
	}
	if !playerRe.MatchString(player) {
		return "", errors.New("paidworkconnect: player: use 1-100 letters, digits and _ . : -")
	}
	return "https://www.paidwork.com/" + page + "/" + app + "?player=" + player, nil
}
