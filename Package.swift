// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "CapacitorAdmobKeder",
    platforms: [.iOS(.v14)],
    products: [
        .library(
            name: "CapacitorAdmobKeder",
            targets: ["googleAdmodPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "7.0.0")
    ],
    targets: [
        .target(
            name: "googleAdmodPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm")
            ],
            path: "ios/Sources/googleAdmodPlugin"),
        .testTarget(
            name: "googleAdmodPluginTests",
            dependencies: ["googleAdmodPlugin"],
            path: "ios/Tests/googleAdmodPluginTests")
    ]
)