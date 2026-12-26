// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "PaidworkConnect",
    platforms: [.iOS(.v13), .macOS(.v10_15), .visionOS(.v1)],
    products: [.library(name: "PaidworkConnect", targets: ["PaidworkConnect"])],
    targets: [
        .target(name: "PaidworkConnect", path: "ios/Sources/PaidworkConnect"),
        .testTarget(name: "PaidworkConnectTests", dependencies: ["PaidworkConnect"], path: "ios/Tests/PaidworkConnectTests"),
    ]
)
