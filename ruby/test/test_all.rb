# frozen_string_literal: true

require "minitest/autorun"
require_relative "../lib/paidwork-connect"

class TestAll < Minitest::Test
  SPEC = JSON.parse(File.read(File.join(__dir__, "../../spec/vectors.json"), encoding: "UTF-8"))

  def test_calls
    refute_empty SPEC["calls"]
    SPEC["calls"].each do |c|
      run = -> { PaidworkConnect.verify_call(c["body"], c["signature"], SPEC["secret"], now: SPEC["now"]) }
      if c["valid"]
        assert_equal [c["event"], c["player"]], [run.call.event, run.call.player], c["name"]
        assert_equal c["fields"], c["fields"].keys.to_h { |k| [k, run.call[k]] }, c["name"]
      else
        assert_raises(PaidworkConnect::InvalidCall, c["name"]) { run.call }
      end
    end
  end

  def test_links
    SPEC["links"].each do |l|
      if l["url"]
        assert_equal l["url"], PaidworkConnect.link(l["app"], l["player"])
        assert_equal l["url"].sub("/connect/", "/wall/"), PaidworkConnect.offerwall_link(l["app"], l["player"])
      else
        assert_raises(ArgumentError, l.inspect) { PaidworkConnect.link(l["app"], l["player"]) }
      end
    end
  end

  def test_no_header_and_no_secret
    assert_raises(PaidworkConnect::InvalidCall) { PaidworkConnect.verify_call("{}", nil, "x") }
    assert_raises(ArgumentError) { PaidworkConnect.verify_call("{}", nil, "") }
  end
end
