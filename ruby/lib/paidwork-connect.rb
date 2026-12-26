# frozen_string_literal: true

require "json"
require "openssl"

# Verifies calls from Paidwork Connect and builds connect links.
module PaidworkConnect
  # The call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing.
  class InvalidCall < StandardError; end

  # event: connected, active, disconnected or test. New names may be added: ignore the ones you do not know.
  # player: your own ID of the person, as you put it in the link.
  Call = Struct.new(:event, :player, :app, :time, keyword_init: true)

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

    Call.new(event: values[0], player: values[1], app: values[2], time: values[3])
  end

  # The address of the connect page. player is your own ID of the person, never a name or an email.
  def self.link(app, player)
    raise ArgumentError, 'app: copy it from your link, for example "blockfox"' unless /\A[a-z0-9-]{2,40}\z/.match?(app)
    raise ArgumentError, "player: use 1-100 letters, digits and _ . : -" unless /\A[A-Za-z0-9_.:-]{1,100}\z/.match?(player)

    "https://www.paidwork.com/connect/#{app}?player=#{player}"
  end
end
