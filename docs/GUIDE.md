# CodeplugMe user guide

Supported radios, using the macOS app, importing repeaters, radio notes, and credits.

[Back to README](../README.md)

## About

CodeplugMe lets you read, edit, and write the codeplug (the channel and settings
memory) of your ham radio over its USB programming cable, without the
manufacturer's Windows-only CPS.

It comes as a macOS app, an Android app, and a command-line tool, all built on
the same Rust core.

## Supported radios

| Radio | What you can edit |
|---|---|
| **AnyTone AT-D878UVII Plus** | DMR and analog. Channels, zones, scan lists, contacts and talk groups, RX group lists, radio IDs. APRS and zone A/B are shown read-only. |
| **QYT KT-5000** | Analog. 200 channels (name, RX/TX, tones, scan skip), VFO channels, common settings like squelch and beep, and the message on the radio's display. |

Both have been tested end to end on real radios: read, edit, write, and read back.

## Before you start

This is an unofficial, reverse-engineered tool. It isn't affiliated with or
supported by AnyTone or QYT, and it comes with no warranty. A bad write or a
cable pulled mid-transfer can leave a radio needing recovery.

- **Back up first.** Read your radio and keep that `.bin` somewhere safe before
  you write anything.
- **Check what you transmit.** Nothing here checks that your frequencies, power,
  or modes are legal for your license or region.

## Using the macOS app

1. **Connect the radio** and open the **Device** pane. Your radio appears in the
   list. Press **Identify** to confirm it's talking.
2. **Read from Radio…** saves the full codeplug to a `.bin` file and offers to
   open it. This is also your backup.
3. **Edit.** The sidebar shows the sections for that radio (channels, zones,
   contacts, and so on). Double-click any row to edit it. Tables sort by column
   and filter from the search field. Undo and redo work as usual (⌘Z, ⇧⌘Z).
4. **Save** (⌘S). Your `.bin` is never touched until you save. Unsaved work is
   kept in a recovery file, so a crash won't lose it.
5. **Write to Radio.** Use the button in the Device pane, or the dropdown in the
   Codeplug toolbar to write what you're looking at, unsaved edits included.
   You'll get a confirmation first, and a progress overlay while it runs.

A few things that help:

- **Duplicates.** Channels that match another channel's frequencies and mode get
  a warning mark. Tick "Duplicates only" to see just those.
- **Zones and group lists** use a two-column picker. Select several on one side
  and move them across in one go, or double-click to move one.
- **Bulk Edit** appears when you select several channels (⌘-click or
  shift-click).
- **Move to Slot…** in a row's context menu moves an entry to another slot and
  updates every zone or list that pointed at it.
- **Save As…** (⇧⌘S) writes to a new file, handy for trying something without
  risking a setup that works.

## Adding nearby repeaters

Both apps can fill a codeplug with repeaters near a location, from
[Hearham](https://hearham.com/repeaters), [RadioID](https://radioid.net) (DMR),
and [RepeaterBook](https://www.repeaterbook.com) (needs your own token). You pick
exactly which ones go in, and a counter stops you picking more than the radio can
hold. **Merge** adds to your codeplug, **Clean** replaces its channels, zones and
scan lists.

- macOS: the **Add Repeaters** toolbar button.
- Android: **More > Add nearby repeaters**.

The KT-5000 only gets analog repeaters. More in
[`repeater-import.md`](repeater-import.md).

## Radio-specific notes

### QYT KT-5000

- **Pick the model by hand.** The KT-5000 isn't auto-detected yet, so choose it
  in the Device pane before reading or writing. Everything else works normally.
- **It reboots after every read or write.** Reconnect before the next step.
- **Display message.** The settings pane's Display message is what the radio
  shows on its screen. Stock radios say `Model:KT-5000`. You can put your
  callsign or anything up to 13 ASCII characters there.
- Power, bandwidth and some other channel flags are shown read-only for now and
  are kept exactly as the radio had them.

### AnyTone AT-D878UVII Plus

- The radio's general settings region is never written, by design. That's why
  APRS and zone A/B are read-only.
- Backups made with older versions of this tool may no longer open. Read a fresh
  one from the radio.

## Getting help when a write goes wrong

If the vendor CPS can't read a radio after this tool wrote to it, follow
[`diagnosing-cps-breakage.md`](diagnosing-cps-breakage.md).

## Credits

Repeater data comes from these services. Thanks to them and the volunteers who
keep their listings up to date:

- [Hearham](https://hearham.com/repeaters), an open repeater directory.
- [RadioID](https://radioid.net), the DMR ID and repeater database.
- [RepeaterBook](https://www.repeaterbook.com), used with your own API token.
  Its results are fetched live and never cached, per its terms.

CodeplugMe isn't affiliated with or endorsed by any of these services.

