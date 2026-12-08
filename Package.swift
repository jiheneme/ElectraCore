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
            url: "https://github.com/jiheneme/ElectraCore/releases/download/1.0.0/ElectraCore.xcframework.zip",
            checksum: "d6dc7c8b85b613b7b417304e2b82e496654fe3dbf9b1ed198288eb7ab0e6e1f9"
        ),
    ]
)
