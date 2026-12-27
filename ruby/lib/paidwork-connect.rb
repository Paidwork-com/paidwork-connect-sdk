# frozen_string_literal: true

require "json"
require "openssl"

# Verifies calls from Paidwork Connect and the offerwall, and builds links.
module PaidworkConnect
  # The call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing.
  class InvalidCall < StandardError; end

  # event: Connect: connected, active or disconnected. Offerwall: reward (add the coins) or reversal (take them back). Both: test.
  #   New names may be added: ignore the ones you do not know.
  # player: your own ID of the person, as you put it in the link.
  # The rest is nil in Connect calls:
  # id: the number of the call, the same when it is repeated. Give coins once per id.
  # coins: how much of your currency, never negative, also in a reversal. With real money: cents.
  # currency: the name of your currency, or USD with real money. offer, offer_id: the offer; surveys have no offer_id.
  # kind: game, survey or task; test for Send a test. country: two letters.
  # your_share_usd: what you earned on this offer in US dollars, before the coins for the person, for example "1.400".
  # amount: only with real money, what the person gets in US dollars, for example "0.98".
  # reverses: only in a reversal, the id of the reward that is taken back.
  # test: true only in test calls.
  Call = Struct.new(:event, :player, :app, :time, :id, :coins, :currency, :offer, :offer_id, :kind,
                    :your_share_usd, :country, :amount, :reverses, :test, keyword_init: true)
  TEXT = %w[id currency offer offer_id kind your_share_usd country amount reverses].freeze
  private_constant :TEXT

  # body: the raw request body. signature: the Paidwork-Signature header.
  def self.verify_call(body, signature, secret, now: Time.now.to_i, tolerance: 300)
    raise ArgumentError, "secret is empty" if secret.to_s.empty?

    m = /\At=([0-9]{1,12}),v1=([a-f0-9]{64})\z/.match(signature.to_s)
    raise InvalidCall, "missing or malformed signature" unless m
    raise InvalidCall, "too old" if (now - m[1].to_i).abs > tolerance

    expected = OpenSSL::HMAC.hexdigest("SHA256", secret, "#{m[1]}.".b + body.b)
    raise InvalidCall, "wrong signature" unless OpenSSL.fixed_length_secure_compare(expected, m[2])

    data = begin
      JSON.parse(body)
    rescue JSON::ParserError
      raise InvalidCall, "not JSON"
    end
    values = data.is_a?(Hash) ? data.values_at("event", "player", "app", "time") : []
    raise InvalidCall, "unexpected content" unless values.size == 4 && values.all?(String)

    text = TEXT.to_h { |k| [k.to_sym, data[k]] }
    coins = data["coins"]
    # Coins without their number or their amount cannot be given once.
    needed = %w[reward reversal].include?(values[0])
    unless text.values.all? { |v| v.nil? || v.is_a?(String) } &&
           (coins.nil? || (coins.is_a?(Integer) && coins >= 0)) &&
           !(needed && (text[:id].to_s.empty? || coins.nil?))
      raise InvalidCall, "unexpected content"
    end

    Call.new(event: values[0], player: values[1], app: values[2], time: values[3], coins: coins,
             test: values[0] == "test" || data["test"] == true, **text)
  end

  # The address of the connect page. player is your own ID of the person, never a name or an email.
  def self.link(app, player)
    make_link("connect", app, player)
  end

  # The address of your offerwall. For an iframe on your website add &in=frame.
  def self.offerwall_link(app, player)
    make_link("wall", app, player)
  end

  def self.make_link(page, app, player)
    raise ArgumentError, 'app: copy it from your link, for example "blockfox"' unless /\A[a-z0-9-]{2,40}\z/.match?(app)
    raise ArgumentError, "player: use 1-100 letters, digits and _ . : -" unless /\A[A-Za-z0-9_.:-]{1,100}\z/.match?(player)

    "https://www.paidwork.com/#{page}/#{app}?player=#{player}"
  end
  private_class_method :make_link
end
