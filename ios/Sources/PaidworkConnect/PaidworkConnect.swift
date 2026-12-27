import Foundation
#if canImport(UIKit) && !os(watchOS)
import UIKit
#endif

/// Opens the page where a person connects a Paidwork account, and your offerwall. Your server learns the result.
public enum PaidworkConnect {
    public enum LinkError: Error, Equatable {
        /// Copy the app from your link, for example "blockfox".
        case invalidApp
        /// Use 1-100 letters, digits and _ . : -
        case invalidPlayer
    }

    /// The address of the connect page.
    /// - Parameters:
    ///   - app: your app's name in the link, from Connect in the Paidwork Ads dashboard
    ///   - player: your own ID of the person: letters, digits and _ . : - (1-100). Never a name or an email.
    public static func link(app: String, player: String) throws -> URL {
        try link(page: "connect", app: app, player: player)
    }

    /// The address of your offerwall, with the same rules as ``link(app:player:)``.
    public static func offerwallLink(app: String, player: String) throws -> URL {
        try link(page: "wall", app: app, player: player)
    }

    private static func link(page: String, app: String, player: String) throws -> URL {
        guard (2...40).contains(app.utf8.count), app.utf8.allSatisfy({ isDigit($0) || isLower($0) || $0 == UInt8(ascii: "-") }) else {
            throw LinkError.invalidApp
        }
        guard (1...100).contains(player.utf8.count),
              player.utf8.allSatisfy({ isDigit($0) || isLower($0) || isUpper($0) || "_.:-".utf8.contains($0) }),
              let url = URL(string: "https://www.paidwork.com/\(page)/\(app)?player=\(player)")
        else {
            throw LinkError.invalidPlayer
        }
        return url
    }

    #if canImport(UIKit) && !os(watchOS)
    /// Opens the connect page in the browser. Returns false when it could not be opened.
    @available(iOSApplicationExtension, unavailable)
    @MainActor
    @discardableResult
    public static func open(app: String, player: String) async throws -> Bool {
        await UIApplication.shared.open(try link(app: app, player: player))
    }

    /// Opens your offerwall in the browser. Returns false when it could not be opened.
    @available(iOSApplicationExtension, unavailable)
    @MainActor
    @discardableResult
    public static func openOfferwall(app: String, player: String) async throws -> Bool {
        await UIApplication.shared.open(try offerwallLink(app: app, player: player))
    }
    #endif

    private static func isDigit(_ c: UInt8) -> Bool { (UInt8(ascii: "0")...UInt8(ascii: "9")).contains(c) }
    private static func isLower(_ c: UInt8) -> Bool { (UInt8(ascii: "a")...UInt8(ascii: "z")).contains(c) }
    private static func isUpper(_ c: UInt8) -> Bool { (UInt8(ascii: "A")...UInt8(ascii: "Z")).contains(c) }
}
