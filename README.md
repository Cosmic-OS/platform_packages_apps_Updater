<!--
SPDX-FileCopyrightText: The LineageOS Project
SPDX-License-Identifier: Apache-2.0
-->

# Updater
Downloads and installs updates of Cosmic-OS, and is the page *System updates* in Settings.


## Official and unofficial builds
An official build (`ro.cos.releasetype` is `OFFICIAL`) looks for updates by itself, once a week unless its owner wants it
more or less often. Every other build never asks a server. Its owner installs updates from a file, with *Install local
update*. In both cases an update has to be signed with the keys of the build that is installed.


## Where updates come from
Every official device has a file in [platform_vendor_ota](https://github.com/Cosmic-OS/platform_vendor_ota), which its
maintainer changes with a pull request. The app reads it from the address in `updater_server_url`, where `{device}` is the
codename. The README there says what the file has to look like.

To try out a file before it is published, put it on a server with https and run this on a debuggable build:

```
adb root
adb shell setprop lineage.updater.uri https://example.com/{device}.json
```

Such a build then behaves as if it were official.


## How it looks
Its pages are made of the same widgets as those of Settings. They wear the theme of the phone through `cosmicpageslib`, see
`ui/PageLook.kt`. So the app is built with the source tree: `m Updater`.
