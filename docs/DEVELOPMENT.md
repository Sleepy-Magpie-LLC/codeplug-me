# CodeplugMe development

Building from source, release builds, and pointers to the developer docs.

[Back to README](../README.md)

## Building from source


For now you build it from source.

1. Install Rust with [rustup](https://rustup.rs).
2. For the macOS app, install Xcode and [XcodeGen](https://github.com/yonaskolb/XcodeGen)
   (`brew install xcodegen`), then run `./build.sh`. The app lands in
   `build/Debug/CodeplugMe.app`.
3. For the command-line tool, run `cargo build --release`. The binary is
   `target/release/codeplugme-cli`.
4. For the Android app, see [`android/README.md`](../android/README.md).
5. To build both release deliverables at once, run `./build-all.sh`. It puts an
   Apple silicon DMG and the Android release APK in `dist/`. Pass `macos` or
   `android` to build just one. The APK is signed when `android/key.properties`
   exists (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`), otherwise
   it is unsigned.

No drivers are needed on macOS. The AnyTone shows up as `/dev/cu.usbmodem*` and
the KT-5000's cable as `/dev/cu.usbserial*`.


## For developers

Building, testing, code layout, release signing, and the protocol details that
matter are in [`developing.md`](developing.md). The design and roadmap
are in [`PLAN.md`](../PLAN.md). Memory maps:
[AnyTone](codeplug-memory-map.md), [KT-5000](qyt-kt5000-memory-map.md).
