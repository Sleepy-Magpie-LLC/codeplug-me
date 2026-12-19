<div align="center">

<img src="CodeplugMe/Assets.xcassets/AppIcon.appiconset/icon_128x128.png" alt="CodeplugMe logo" width="96">

# CodeplugMe

**Read, edit, and write your ham radio's codeplug on a Mac, Android phone, or the command line.**

[![Release](https://img.shields.io/github/v/release/Sleepy-Magpie-LLC/codeplug-me?style=flat-square)](https://github.com/Sleepy-Magpie-LLC/codeplug-me/releases)
![Platform](https://img.shields.io/badge/platform-macOS%20%7C%20Android%20%7C%20CLI-lightgrey?style=flat-square)
![Built with](https://img.shields.io/badge/built%20with-Rust-orange?style=flat-square)
![License](https://img.shields.io/badge/license-MIT-blue?style=flat-square)

<img src="docs/images/hero.png" alt="CodeplugMe on macOS showing the KT-5000 channel table" width="720">

</div>

## What it does

CodeplugMe talks to your radio over its USB programming cable. You can back up the channel and settings memory (the codeplug), edit it, and write it back. No Windows-only vendor software needed.

Supports the AnyTone AT-D878UVII Plus and the QYT KT-5000.

> This is an unofficial, reverse-engineered tool. A bad write can leave a radio needing recovery. Back up first, and check that what you transmit is legal where you live.

## Why use it

- 🖥️ **Native apps.** A macOS app and an Android app, plus a CLI.
- 🔍 **Easy editing.** Sortable, searchable tables, bulk edit, undo and redo, and duplicate warnings.
- 📡 **Nearby repeaters.** Fill a codeplug from Hearham, RadioID, or RepeaterBook in a few clicks.
- 🔒 **Safe by design.** Writes ask first, and your `.bin` backup is untouched until you save.
- 🧩 **One Rust core.** All three apps share the same code.

## Install

Download the macOS DMG or Android APK from the [releases page](https://github.com/Sleepy-Magpie-LLC/codeplug-me/releases). No drivers are needed on macOS.

<details>
<summary>Other install options</summary>

Build the CLI from source (needs [Rust](https://rustup.rs)):

```bash
git clone https://github.com/Sleepy-Magpie-LLC/codeplug-me.git
cd codeplug-me
cargo build --release
```

The binary is `target/release/codeplugme-cli`. For the macOS and Android apps, see [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

</details>

## Quick start

1. Plug in the radio and open the **Device** pane. Press **Identify**.
2. Press **Read from Radio...** to save a backup `.bin`.
3. Edit, then **Save** (Cmd+S).
4. Press **Write to Radio** and confirm.

<img src="docs/images/demo.gif" alt="CodeplugMe CLI help" width="720">

More: [User guide](docs/GUIDE.md) · [CLI reference](docs/CLI.md)

## Development

```bash
cargo build --release   # CLI
./build.sh              # macOS app (needs Xcode and XcodeGen)
cargo test --workspace
```

See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for setup, releases, and internals.

---

<div align="center">
<sub>MIT License · Made by <a href="https://github.com/Sleepy-Magpie-LLC">Sleepy Magpie</a></sub>
</div>
