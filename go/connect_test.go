package paidworkconnect

import (
	"encoding/json"
	"errors"
	"os"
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
		if !c.Valid && !errors.Is(err, ErrInvalidCall) {
			t.Errorf("%s: accepted, %v", c.Name, err)
		}
	}
	for _, l := range spec.Links {
		got, err := Link(l.App, l.Player)
		if l.URL != nil && (err != nil || got != *l.URL) {
			t.Errorf("%s %s: %s %v", l.App, l.Player, got, err)
		}
		if l.URL == nil && err == nil {
			t.Errorf("accepted app %q player %q", l.App, l.Player)
		}
	}
	if _, err := VerifyCall([]byte("{}"), "", ""); err == nil || errors.Is(err, ErrInvalidCall) {
		t.Error("an empty secret must be its own error")
	}
}
