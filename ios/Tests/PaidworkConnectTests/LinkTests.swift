import XCTest
@testable import PaidworkConnect

final class LinkTests: XCTestCase {
    private struct Spec: Decodable {
        struct Link: Decodable {
            let app: String
            let player: String
            let url: String?
        }
        let links: [Link]
    }

    func testLinks() throws {
        var root = URL(fileURLWithPath: #filePath)
        for _ in 0..<4 { root.deleteLastPathComponent() }
        let spec = try JSONDecoder().decode(Spec.self, from: Data(contentsOf: root.appendingPathComponent("spec/vectors.json")))
        XCTAssertGreaterThan(spec.links.count, 10)
        for l in spec.links {
            if let url = l.url {
                XCTAssertEqual(try PaidworkConnect.link(app: l.app, player: l.player).absoluteString, url)
                XCTAssertEqual(try PaidworkConnect.offerwallLink(app: l.app, player: l.player).absoluteString, url.replacingOccurrences(of: "/connect/", with: "/wall/"))
            } else {
                XCTAssertThrowsError(try PaidworkConnect.link(app: l.app, player: l.player), "\(l)")
            }
        }
    }
}
