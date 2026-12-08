# Full Chromium Android build

This repository now builds the **full open-source Chromium browser for Android**.
It does not use Android System WebView as the page-rendering engine.

## Pinned source

`VERSION` pins Chromium to `158.0.8127.107`, the full Stable Android release
published on 1 December 2026. Chrome 159 had only entered an early-Stable rollout
on 2 December, so it is not used as the general Stable baseline yet.

The source is fetched from the official Chromium Git repository with
`depot_tools`. The full Chromium source tree is deliberately not copied into
this smaller product repository; it is checked out on the dedicated build host
and compiled into the APK.

## Product build target

The build uses the upstream target:

```bash
autoninja -C out/WebviewBrowser chrome_public_apk
```

This is the full browser target (ChromePublic.apk), not Content Shell and not
Android WebView. The public Chromium browser target uses the browser code,
Blink, V8, browser UI, tab model, history, bookmarks, downloads, permissions,
settings and the other Chromium browser services.

The GN arguments set:

- Android ARM64
- optimized official-style release build (`is_official_build = true`)
- Chromium public SDK toolchain and target SDK 37
- Stable channel branding with Android application ID `com.webviewbrowser`

Keeping the existing application ID and signing certificate is necessary for
Android to recognize this as an update to the existing Webview Browser package.

## Branding

Before GN generation, `scripts/apply_chromium_branding.py`:

- changes Chromium's product strings to **Webview Browser**
- copies the repository's official titled launcher PNGs into the five
  `res_chromium_base/mipmap-*/app_icon.png` density resources consumed by
  Chromium's public APK resource overlay
- preserves Chromium's original adaptive launcher XML and layered icon resources

The icon files are extracted from `Webview_Browser_Icones_Android.zip` by
`scripts/install_android_icons.sh`.

## Build host requirement

The full Chromium checkout/build is not suitable for a normal GitHub-hosted
runner. The official Chromium Android build instructions require a 64-bit
Linux x86-64 machine, at least 100 GB free disk space, and at least 8 GB RAM;
more than 16 GB RAM is highly recommended.

Register a repository self-hosted Actions runner with these labels:

- `self-hosted`
- `linux`
- `x64`
- `chromium-builder`

The first workflow run installs the Android build dependencies by running
`sudo -n ./build/install-build-deps.sh --android`. The runner user must have
passwordless sudo for this setup step. A marker in `$CHROMIUM_ROOT` prevents
the dependency installation from running again on later builds.

The runner's home directory should have at least 100 GB free and preferably
more than 16 GB RAM. Do not put the Chromium checkout on a temporary filesystem
that is cleared between jobs; the script keeps it under `$HOME/chromium` to
reuse the checkout and build output.

## Build and release

Run the GitHub Actions workflow **Webview Browser — Full Chromium Android**.
It fetches/synchronizes the pinned Chromium source, applies branding, builds
`chrome_public_apk`, signs the resulting APK with the repository's existing
GitHub Actions secrets, and publishes the APK, V4 `.idsig` and SHA-256 sums.

Required repository secrets remain:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_PASSWORD`
- `KEY_ALIAS`

The actual Chromium build is not run on the ordinary `ubuntu-latest` runner:
it remains queued until a matching self-hosted Linux runner is registered.

## Important distinction

`chrome_public_apk` is the public, open-source Chromium browser target used for
local development and testing. It is the correct full-browser codebase for this
project, but it is not Google's signed Play Store Chrome build and does not
contain Google's proprietary services or branding. WebView is a separate
Chromium target and is not being built here.
