package paidworkconnect

import (
	"encoding/json"
	"errors"
	"os"
	"strings"
	"testing"
	"time"
)

func TestSpec(t *testing.T) {
	raw, err := os.ReadFile("../spec/vectors.json")
	if err != nil {
		t.Fatal(err)
	}
	var spec struct {
		Secret string
		Now    int64
		Calls  []struct {
			Name, Body, Signature, Event, Player string
			Valid                                bool
			Fields                               struct {
				ID, Currency, Offer, Kind, Country, Amount, Reverses string
				Coins                                                int64
				OfferID                                              string `json:"offer_id"`
				YourShareUSD                                         string `json:"your_share_usd"`
				Test                                                 bool
			}
		}
		Links []struct {
			App, Player string
			URL         *string
		}
	}
	if err := json.Unmarshal(raw, &spec); err != nil || len(spec.Calls) == 0 || len(spec.Links) == 0 {
		t.Fatal("no cases", err)
	}
	for _, c := range spec.Calls {
		got, err := VerifyCallAt([]byte(c.Body), c.Signature, spec.Secret, time.Unix(spec.Now, 0))
		if c.Valid && (err != nil || got.Event != c.Event || got.Player != c.Player) {
			t.Errorf("%s: %v %v", c.Name, got, err)
		}
		f := c.Fields
		want := Call{
			Event: got.Event, Player: got.Player, App: got.App, Time: got.Time,
			ID: f.ID, Coins: f.Coins, Currency: f.Currency, Offer: f.Offer, OfferID: f.OfferID, Kind: f.Kind,
			YourShareUSD: f.YourShareUSD, Country: f.Country, Amount: f.Amount, Reverses: f.Reverses, Test: f.Test,
		}
		if c.Valid && got != want {
			t.Errorf("%s: %+v, want %+v", c.Name, got, want)
		}
		if !c.Valid && !errors.Is(err, ErrInvalidCall) {
			t.Errorf("%s: accepted, %v", c.Name, err)
		}
	}
	for _, l := range spec.Links {
		got, err := Link(l.App, l.Player)
		if l.URL != nil && (err != nil || got != *l.URL) {
			t.Errorf("%s %s: %s %v", l.App, l.Player, got, err)
		}
		wall, wallErr := OfferwallLink(l.App, l.Player)
		if l.URL != nil && (wallErr != nil || wall != strings.Replace(*l.URL, "/connect/", "/wall/", 1)) {
			t.Errorf("%s %s: %s %v", l.App, l.Player, wall, wallErr)
		}
		if l.URL == nil && (err == nil || wallErr == nil) {
			t.Errorf("accepted app %q player %q", l.App, l.Player)
		}
	}
	if _, err := VerifyCall([]byte("{}"), "", ""); err == nil || errors.Is(err, ErrInvalidCall) {
		t.Error("an empty secret must be its own error")
	}
}
