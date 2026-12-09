// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "ElectraCore",
    platforms: [
        .iOS(.v17),
    ],
    products: [
        .library(
            name: "ElectraCore",
            targets: ["ElectraCore"]
        ),
    ],
    targets: [
        .binaryTarget(
            name: "ElectraCore",
            path: "shared/build/XCFrameworks/debug/ElectraCore.xcframework"
        ),
    ]
)
