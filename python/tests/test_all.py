import json
import pathlib
import unittest

from paidwork_connect import InvalidCall, connect_link, offerwall_link, verify_call

SPEC = json.loads((pathlib.Path(__file__).parents[2] / "spec" / "vectors.json").read_text("utf-8"))


class All(unittest.TestCase):
    def test_calls(self):
        for c in SPEC["calls"]:
            for body in (c["body"], c["body"].encode()):
                with self.subTest(c["name"]):
                    if c["valid"]:
                        call = verify_call(body, c["signature"], SPEC["secret"], now=SPEC["now"])
                        self.assertEqual((call.event, call.player), (c["event"], c["player"]))
                        self.assertEqual({k: getattr(call, k) for k in c["fields"]}, c["fields"])
                    else:
                        with self.assertRaises(InvalidCall):
                            verify_call(body, c["signature"], SPEC["secret"], now=SPEC["now"])

    def test_links(self):
        for link in SPEC["links"]:
            with self.subTest(link):
                if link["url"]:
                    self.assertEqual(connect_link(link["app"], link["player"]), link["url"])
                    self.assertEqual(offerwall_link(link["app"], link["player"]), link["url"].replace("/connect/", "/wall/"))
                else:
                    with self.assertRaises(ValueError):
                        connect_link(link["app"], link["player"])

    def test_no_header_and_no_secret(self):
        with self.assertRaises(InvalidCall):
            verify_call("{}", None, SPEC["secret"])
        with self.assertRaises(ValueError):
            verify_call("{}", "", "")


if __name__ == "__main__":
    unittest.main()
