# Releasing Jacket 1.0.0

Your checklist for the first Play and GitHub release. Work top to bottom. Form answers are in
[`docs/play-store.md`](docs/play-store.md); listing text is in
`fastlane/metadata/android/en-US/`.

## 0. Before you start

- [ ] `app/build.gradle.kts` has `versionCode = 7` and `versionName = "1.0.0"`.
- [ ] `fastlane/metadata/android/<language>/changelogs/7.txt` (all 18 languages) still matches what shipped.
- [ ] The known limitations in section 8 are still true. If not, remove them from
      every language's `full_description.txt`.

## 1. applicationId (done)

The applicationId is `app.usefriendly.jacket` (from usefriendly.app), set in
`app/build.gradle.kts` since 1.0.0-rc.3. Once the app is published on Play it can never change.
The `namespace` and the Kotlin package (`io.github.friendlyglobal.jacket`) stay as they are; only
the applicationId is the app's identity.

Builds before rc.3 used `io.github.friendlyglobal.jacket`, so they install as a separate app:
testers should save a backup in the old app (Settings › Backup), install the new one, restore it,
and add their book files again.

## 2. The release key (done)

Created on 11 November 2026 for the GitHub 1.0.0:

- Keystore: `~/keys/jacket-release.jks` (PKCS12, RSA 4096, valid until 2054), alias `jacket`.
- Password: in the macOS Keychain, item *Jacket release signing key*. Show it with
  `security find-generic-password -a jacket-release -w`. The store and the key share it.
- Certificate SHA-256:
  `C3:3C:28:BA:6A:83:0E:A2:BB:5E:7A:AD:89:01:B6:1C:26:4E:48:B6:A7:95:42:CC:48:49:32:A6:E4:7F:D7:06`
- `keystore.properties` in the repository root points at it, and git ignores it.

Back up the `.jks` file and its password now: put both in your password manager, and keep one
offline copy. Android only installs an update signed with the same key. If the key or its
password is lost, everyone who installed Jacket from GitHub has to uninstall to update.

## 3. Sign and build

`keystore.properties` in the repository root (already set up on this Mac) looks like this:

```properties
storeFile=/Users/you/keys/jacket-release.jks
storePassword=...
keyAlias=jacket
keyPassword=...
```

- An absolute `storeFile` path avoids any doubt about where a relative path is resolved from.
- [ ] Confirm git ignores it: `git check-ignore -v keystore.properties` must print a matching
      rule. If it prints nothing, add `keystore.properties` and `*.jks` to `.gitignore` before
      anything else.

Build:

```sh
./gradlew :app:bundleRelease     # app/build/outputs/bundle/release/app-release.aab (Play)
./gradlew :app:assembleRelease   # app/build/outputs/apk/release/app-release.apk (GitHub)
```

The natural voices aren't in the app: it downloads the one a book needs the first time someone
listens (see "Natural voices" in section 6). The APK is about 36 MB and the bundle about 43 MB,
most of either the voice engine for three kinds of processor; Play sends each phone only its own.
The APK runs on any phone (it carries the voice engine for 64-bit and 32-bit ARM and for
x86-64). The first build downloads the voice engine from sherpa-onnx's GitHub releases and checks
it against the SHA-256 checksum in `app/build.gradle.kts`; after that it builds offline.

Without `keystore.properties`, the release build falls back to the debug key, so test builds
keep installing over each other. Play rejects debug-signed bundles, so check the signature
before uploading:

```sh
keytool -list -v -keystore ~/keys/jacket-release.jks -alias jacket | grep 'SHA256:'
keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab | grep 'SHA256:'
```

The two SHA-256 fingerprints must match. Also check the permissions:
`aapt2 dump permissions app/build/outputs/apk/release/app-release.apk`
(`aapt2` is in `$ANDROID_HOME/build-tools/<version>/`). `INTERNET` is there for two uses only:
downloading a natural voice (`voice/VoiceDownload.kt`), and Google's cloud voices for a listener
who adds a key of their own (`voice/CloudSpeech.kt`). `NetworkUseTest` fails the build if any
other source file opens a connection, and `reader/OfflinePages.kt` keeps books' pages off the
network. Read any change to those four files, and any new network permission, with care before a
release.

Signatures and existing installs:

- Earlier test APKs (`dist/`, 0.1.0 to 0.3.0, and the GitHub "test build" pre-releases) are
  debug-signed. Testers must uninstall them before installing a release-signed APK or the Play
  version, and uninstalling deletes their library: export a backup first (Settings › Backup) and
  restore it after. The 0.x builds have no backup export, so their users re-add their books.
- GitHub builds are signed with the release key. On Play, choose to sign with that same key
  (section 5, step 2), so a phone that installed from GitHub can update from Play and the other
  way round. If Play signs with a key Google makes instead, switching between the two means
  uninstalling (export a backup first).

## 4. Publish the privacy policy

Play needs the URL before you can finish App content, and the app links to it from
Settings › About.

The policy lives on the Friendly website, https://usefriendly.app/products/jacket/privacy/,
with the product page at `/products/jacket/` and support at `/products/jacket/support/`. They
come from `app/products/jacket/` in gabesanto/friendly-website (PR #63 added them).

1. Merge that PR and wait for the Cloudflare build to deploy.
2. Open the privacy URL on your phone and check that it loads without signing in.

`PRIVACY.md` here is the source. When it changes, update the website's
`app/products/jacket/privacy/page.tsx` and its date in the same week. `docs/privacy.html` is
the older standalone copy; you don't need to turn on GitHub Pages for it.

## 5. Play Console

1. **Create app:** name from `title.txt`, default language English (United States), App, Free.
2. **Play App Signing:** when you upload the first bundle, choose to use your own app signing
   key instead of one Google generates, and upload `~/keys/jacket-release.jks` the way the
   console explains (it gives you a small encryption tool, PEPK). Then Play and GitHub copies
   are signed the same and update each other. Google holds a copy as the app signing key, and
   you can register a separate upload key there if you like.
3. **Internal testing first:** *Testing → Internal testing → Create new release*. Upload the
   AAB, name the release `1.0.0 (7)`, paste `changelogs/7.txt` as release notes, add your
   testers' email list, roll out, and install through the opt-in link.
4. **Main store listing:** paste `title.txt`,
   `short_description.txt` and `full_description.txt`; upload the graphics from
   `fastlane/metadata/android/en-US/images/` (sizes in `docs/play-store.md`, section 5).
5. **Store settings:** category Books & Reference, contact email, website.
6. **App content:** privacy policy URL, ads (No), app access, content rating, target audience,
   Data safety, foreground service declaration, advertising ID, and the remaining
   declarations, all from `docs/play-store.md`.
7. **Production access:** if your developer account is a personal account created after
   13 November 2023, Play requires a closed test with at least 12 opted-in testers for 14
   consecutive days before you can apply for production. Internal testing does not count.
   Check the current numbers on the console dashboard. It is the slowest step: start the closed
   test as early as you can, with whatever build is ready, and let the days run while you polish.

## 6. GitHub release

- Tag `v1.0.0` as a full release (not a pre-release), and attach the APK renamed to
  `Jacket-1.0.0.apk`.
- Release notes: `changelogs/7.txt`, plus the signature note from section 3 (uninstall earlier
  test builds first).
- Optional: list the APK's checksum (`shasum -a 256 Jacket-1.0.0.apk`).
- Android developer verification: Google has started requiring, region by region, that apps
  installed outside Play on certified devices come from a verified developer with a registered
  package name and signing certificate. Check Play Console's developer verification page and
  register the package name and your upload certificate so the GitHub APK keeps installing.

### Natural voices (a separate release)

The voices are assets of the GitHub pre-release
[`voices-1`](https://github.com/friendlyglobal/jacket/releases/tag/voices-1), one asset per file,
named `<pack>.<file>` (`supertonic3.vocoder.int8.onnx`), with `SHA256SUMS` and the licence texts.
`app/src/main/assets/voices/catalog.json` names the release and each file's size and SHA-256;
the app keeps a downloaded file only if both match.

- Never delete a voices release or replace a file in it: every Jacket that shipped with its
  catalog downloads from it. Never mark it as the latest release.
- A changed or new voice is a new release, `voices-2`: change the recipe in
  `app/build.gradle.kts` (the `FetchVoices` tasks), make the files, upload them under the same
  names, and change the catalog (its `download` address, and each file's `bytes` and `sha256`).
  Then `./gradlew :app:checkVoiceCatalog` must pass: it makes the files again and compares them
  with the catalog.

## 7. Real-device test matrix

| Device | Check |
| --- | --- |
| Pixel Fold / Pixel 9 Pro Fold | Cover appears on the outer screen while you read inside; folding and unfolding keeps your place; two-page spread when unfolded; turning the cover off in Settings works. |
| Galaxy Z Fold | Outer-display support may differ from Pixel. Either the cover works or the option is hidden; reading and the two-page spread work. |
| Galaxy Z Flip | The *Jacket cover* widget can be added under Settings › Cover screen › Widgets, fills the Flex Window, and updates when you switch books. |
| A regular phone | No outer screen: outer-screen features hide gracefully; the home-screen widget works. |

On any device:

- [ ] Import each format (EPUB, PDF, CBZ, TXT) through Add books, Open with and Share.
- [ ] EPUB read-aloud keeps playing with the screen off for 10+ minutes.
- [ ] Natural voices, on a real phone (an emulator on a fast computer says little about speed):
      the first sentence starts within a couple of seconds, sentences follow without gaps, the
      words ink in near enough in time, a change of speed is heard at once, pausing and playing
      carries on mid-sentence, and the phone doesn't get hot over 20 minutes. On an old or cheap
      phone, check that the player says the voice is too much for it and that the phone's voice
      then works. `adb logcat -s JacketVoice` shows how long the model takes to load, and says
      whenever the voice is made a little rougher or finer to suit the phone ("Steps 5 to 4").
      After `adb shell setprop log.tag.JacketVoice DEBUG` it has a line for every sentence made:
      how long it took, the pace the phone is going by, and what a finer voice would cost.
- [ ] Listening with a book open, the screen turns off after the phone's own timeout while the
      voice reads on; turned on again, the page is at the sentence being read, inked as far as
      the voice has got. Paused, the screen stays on. With Settings › Listening › *Keep the
      screen on while listening* on, it stays on while the voice reads too. About once a minute
      `adb logcat -s JacketVoice` says what listening costs ("Listening: 9.4 s of processor time
      per minute of speech ..., 2 threads, 5 steps, ... thermal status none, screen off").
- [ ] Voices, starting with none on the phone (Settings › Voice › Remove): the first Listen
      offers the download (its size, GitHub, the IP address) while the phone's voice reads
      already; the player shows the download's progress, and the natural voice takes over at the
      end of a sentence. Cancel, then Download, carries on where it stopped; so does opening
      Jacket again after force-stopping it mid-download. On mobile data it says the size and
      asks first. Remove frees the space. `adb logcat -s JacketVoice` shows the byte each file
      starts from and that its size and SHA-256 matched.
- [ ] Updating from 1.5 (voices inside the app): the first Listen says once that voices now
      download separately, and the voice chosen before is the one that reads once it's here.
- [ ] Listening started from headphones, the notification or a car never asks anything: a voice
      already on the phone reads, or the phone's own.
- [ ] A book in a language the natural voices don't speak (Chinese) is read by the phone's voice.
- [ ] A Portuguese book on a phone set to Portuguese (Brazil) starts on Sofia, and with Caio one
      in the old spelling (a free edition of *Dom Casmurro*) is read naturally: "elle" as "ele",
      "titulo" as "título".
- [ ] Prepared speech: listen for a minute, stop, and plug the phone in. After a few minutes
      `adb logcat -s JacketVoice` says "Prepared: ... min of speech ready ahead"; unplugged,
      Listen reads it with next to no processor time. Turning *Get ready while charging* off
      deletes it. (`adb shell cmd jobscheduler run -f app.usefriendly.jacket 1248556033` doesn't
      wait for the charger.)
- [ ] The cloud voice, with a Google Cloud key of your own (what is read counts against its free
      characters): a wrong key is refused in plain words; a right one lists the voices; a book is
      read; in flight mode, a voice on the phone reads on from the same sentence; *Remove the key*
      goes back to a voice on the phone.
- [ ] An open foldable: the library has the whole width, with no cover, button or player across
      the crease; opened and shut, it keeps its place. Settings and the reader's sheets part at the
      crease; the handle drags and settles back on it; half-open, the panes stay on either side.
- [ ] The welcome, on a foldable and on an ordinary phone, and "Try a sample book" on its last page.
- [ ] Lock-screen controls: play, pause, skip.
- [ ] Headphone button play/pause; unplugging wired or disconnecting Bluetooth headphones pauses.
- [ ] Sleep timer, both modes: a set time, and end of chapter.
- [ ] Volume keys turn pages when enabled; check what they do while read-aloud is playing.
- [ ] Export a backup, install fresh (uninstall, or a second device), import it, and check
      positions, bookmarks, highlights, notes and settings.
- [ ] Optional, to confirm the privacy policy's backup claims:
      `adb shell bmgr backupnow app.usefriendly.jacket`, uninstall, reinstall from
      the same source, and check that reading data returns and book files don't.
- [ ] A fresh install from the Play internal test, as well as the GitHub APK.

## 8. Known limitations

Mention these in the listing while they are still true (both are in every language's
`full_description.txt`, under "Good to know"):

- Read-aloud for TXT books stops when the app goes to the background. Only EPUB read-aloud
  keeps playing.
- DRM-protected books can't be opened.
