# CodeplugMe CLI reference

The command-line tool and KT-5000 rescue commands.

[Back to README](../README.md)

## Command line

```sh
codeplugme-cli ports                         # list ports; radios are marked
codeplugme-cli info                          # identify the connected radio
codeplugme-cli backup my-codeplug.bin        # read the radio to a file
codeplugme-cli restore my-codeplug.bin --force   # write a file to the radio
codeplugme-cli dump my-codeplug.bin          # show a codeplug as JSON
codeplugme-cli edit my-codeplug.bin edits.json -o edited.bin   # apply JSON edits
```

Add `--port /dev/cu.usbmodemXXXX` if more than one radio is connected.
`backup`, `dump`, `dump-range` and `edit` never write to the radio. `restore`
won't run without `--force`.

An `edits.json` lists changes per section: `channels`, `zones`, `contacts`,
`group_lists` and `radio_ids` to update by index, plus `add_*` and `remove_*`
arrays. This adds a talk group and a DMR channel that uses it:

```json
{
  "add_contacts": [{"name": "LOCAL 2", "number": 2, "call_type": "group"}],
  "add_channels": [{"name": "TG2 TS1", "rx_frequency_hz": 439000000,
                    "mode": "digital", "color_code": 1, "time_slot": 1,
                    "contact_index": 0}]
}
```

### Rescuing a KT-5000 stuck in a reboot loop

A normal write needs about 18 seconds of steady connection. A radio stuck
rebooting won't give you that, so the `rescue` commands keep reconnecting and
pick up where they left off.

```sh
codeplugme-cli rescue watch --port /dev/cu.usbserial-10 --seconds 30  # listen only
codeplugme-cli rescue knock --port /dev/cu.usbserial-10   # how long the link stays up
codeplugme-cli rescue verify kt5000-backup.bin            # compare radio to a backup
codeplugme-cli rescue write kt5000-backup.bin --address 0x0000 --length 0x3100 --force
```

Always run `rescue verify` after a `rescue write`. A reset mid-transfer can
silently drop a block, and the read-back is how you catch it. Only
`rescue write` writes to the radio.

