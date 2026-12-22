# Jacket

**Let your foldable wear your book.** Jacket is a free, open-source e-reader for Android. Pages
turn like paper, natural voices read any book aloud on the phone itself, and on a foldable the
outer screen shows the cover of the book you're reading, like album art.

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/tenInchScreenshots/1.png" width="100%" alt="A folded phone showing a book's cover, the sentence being read and the player, next to the same book open as a two-page spread">
</p>

**[Download for Android](https://github.com/friendlyglobal/jacket/releases/latest)** ·
Google Play: coming soon ·
[Website](https://usefriendly.app/products/jacket/) ·
[Privacy policy](https://usefriendly.app/products/jacket/privacy/) ·
[Support](https://usefriendly.app/products/jacket/support/)

<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="24%" alt="Let your foldable wear your book: the folded phone shows the cover, the sentence being read and the player">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="24%" alt="Or just listen: the page with the sentence being read highlighted, and the player">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="24%" alt="Real pages, turned like paper: a page lifting under the finger">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="24%" alt="Your library: covers in a grid, with shelves, sorting and search">
</p>
<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="24%" alt="Your next book starts here: 114 free classics in 16 languages">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="24%" alt="Make it yours: text size, typeface, page colour and layout">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/7.png" width="24%" alt="Give any book a new cover: a photo, or a design in your colours">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/8.png" width="24%" alt="Your books stay yours: no accounts, no ads, no analytics, no tracking">
</p>

- **The cover, on the outside.** While you read inside a foldable, the outer screen shows the
  book's cover edge to edge and follows your reading. Fold it shut and the cover can stay on,
  with a player while it reads aloud. On a Galaxy Z Flip it's a cover-screen widget.
- **Real pages.** The page lifts under your finger and turns like paper. Unfold the phone for a
  two-page spread.
- **Or just listen.** Natural voices speak 31 languages, right on your phone. The one your book
  needs downloads once, the first time you listen, and then works with no internet. Each word
  lights up as it's read, and the page turns with the voice.
- **Your own books, and free ones.** EPUB, PDF, FB2, CBZ comics and plain text, plus 114 classics in
  16 languages to download for free.
- **Your books stay on your phone.** Jacket goes online only for a voice, and only when you say
  so: to download one from GitHub, once, or, if you add a Google Cloud key of your own, to have
  Google's cloud voices read to you. No accounts, no ads, no analytics, no tracking.
- **In 18 languages**, with Brazilian voices for Brazilian readers.

## Install

- **From GitHub:** open the [latest release](https://github.com/friendlyglobal/jacket/releases/latest),
  download `Jacket-1.7.0.apk` and open it. Your browser asks once to be allowed to install apps.
  It's about 36 MB, and it runs on Android 8 and later; the natural voice downloads the first
  time you listen. Later
  versions install over it the same way, keeping your books and places.
- **Google Play:** coming soon.

> **Coming from a test build?** Test builds were signed for testing, so this release can't
> install over them. In the test build, save a backup (Settings › Backup), then uninstall it,
> install the release, restore the backup and add your book files again: each one finds its
> place and notes.

Reports from Pixel Fold, Galaxy Z Fold/Flip and Razr owners are very welcome in
[issues](https://github.com/friendlyglobal/jacket/issues).

## Everything it does

### Reading
- **Your own files:** EPUB, PDF, FB2, CBZ comics and plain text. Use **Add books**, or *Open with* /
  *Share* from any app (shared text becomes a book too). Jacket keeps a private copy and pulls out
  the title, author and cover, generating a typographic cover when a file has none.
- **Real pages for EPUB**, rendered by [Readium](https://readium.org), the open-source toolkit
  behind many reading apps: proper pagination, publisher styles, images and links. Pages turn
  like paper: the page lifts off under your finger and slides over the next with a soft shadow,
  then settles with a spring. Or pick another turn: *Curl* folds the page over like a leaf of a
  book, *Cards* deals it away on a spring, *Slide* keeps Readium's plain strip of pages. At the
  first and last page the sheet gives a little and springs back. Swipe or tap the outer edges to
  turn; tap anywhere else for the controls. Unfolded (or in
  landscape), you get a two-page spread. Or switch to continuous scrolling, where taps only
  bring up the controls.
- **Contents and progress:** the book's own table of contents, sub-chapters included, with the
  chapter you're in tracked as you read (even when a whole book is one file), "pages left in
  chapter" (or, once Jacket has seen your pace in the book, the minutes left), and a smooth
  scrubber that previews the chapter under your thumb. After a jump through the contents, a
  search or the scrubber, a "Back" pill returns you to the page you left.
- **Comforts, each with its own switch:** swipe up or down the page's left edge for brightness
  and its right edge for warmth; light pages that turn dark with the phone's dark theme; and a
  tabletop mode that, half-folded on a table, puts the page above the fold and page-turn buttons
  (or the read-aloud player) below it.
- **Book posture:** held half-open like a paperback, the fold is the spine. A page sits on each
  side of it at any text size, the words keep clear of it, and the controls move onto the
  right-hand page instead of lying across the fold.
- **Typography:** Literata (Google's typeface for long reading), Atkinson Hyperlegible and
  OpenDyslexic, alongside the system serif and sans and the book's own fonts. Text size, line
  spacing, margins, justified text with hyphenation, and Book, Paper, Dark or Black pages.
  Settings apply live and keep your place.
- **Keys, page-turners and a mouse:** arrow keys, Page Up/Down and Space turn pages (the arrows
  follow a right-to-left book), a Bluetooth page-turner works without touching the screen, and a
  mouse wheel turns pages. While a book is read aloud, Space pauses it. Volume keys can turn pages too.
- **Footnotes in a pop-up:** tap a note number and the note opens over the page, with a way to
  go to it in the book. Works in books that mark their notes and in many that don't.
- **Bookmarks, highlights and notes:** tap the ribbon to bookmark a page. Press and hold text to
  highlight it in one of five colours, add a note, copy, share, or send it to Translate and other
  text apps. With TalkBack or a keyboard, the highlighter button on the top bar marks the sentence
  being read aloud, or the first paragraph on the page, and takes a note for it. Everything is listed next to the contents. A book's highlights and notes can be
  shared as text in one go or saved as a Markdown file, and Settings saves every book's at once.
  PDFs have them too (see below).
- **Search inside the book**, with results streaming in and the match marked on the page: in
  EPUBs, FB2 books and text files, and in PDFs on Android 15 (or Android 12 to 14 with the
  latest Google Play system update), where a result is marked on the PDF's own page.
- **Finishing a book:** the last page offers to mark it finished and suggests what to read next;
  finished books move to their own shelf.
- **Text files and shared text** open in the same reader as EPUBs: real pages, contents from
  their chapter headings, highlights and notes, search and bookmarks. Old encodings (Windows,
  Russian, Japanese, Chinese, Korean) are read correctly.
- **FB2 books** (`.fb2`, and zipped as `.fb2.zip`) open in that reader too. Their sections are
  the contents, their notes open in the pop-up, and epigraphs, poems, tables and pictures are set
  as such. Files saved as windows-1251 are read correctly.
- PDFs render with Android's `PdfRenderer`, comics page by page.
  Pinch or double-tap to zoom PDFs and comics. Your place is saved as you read.
- **PDFs read aloud and searched.** Where Android hands over a PDF's words (Android 15, or 12 to
  14 with the latest Google Play system update), Listen reads a PDF with the same voices: the
  pages turn with it and the sentence being read is marked where it's drawn. Running headers and
  page numbers are skipped, columns are read in order, and a PDF's own contents list gives
  chapters. Search finds words in it and marks them on the page.
- **Highlights and notes on PDFs**, on those same phones. Press and hold a word and drag the
  handles to choose more, across a column or a page. The menu highlights in five colours, takes
  a note, copies, shares, opens "Say it this way" or reads aloud from there. Highlights are drawn
  on the page and follow zoom and scroll, and a tap on one opens it. They are listed with the
  contents with their page, saved with "Save as a file", kept in backups and carried between
  your devices by catch-up. A highlight is kept as its page, its words and a few words either
  side, so it is found again on another device. On an older Android, where a PDF's words can't
  be read, a PDF's highlights are listed and can't be made or shown on the page: Jacket says so.
- **Password-protected PDFs** ask for their password, then open to be read and read aloud like
  any other. Jacket can remember the password for that book, on the phone only and never in a
  backup, and forget it again from the book's menu. (Android 15, or Android 12 to 14 with the
  latest Google Play system update; older phones say why they can't.)

### Listening
- **Natural voices, on the phone.** Ten voices that sound like a person reading
  ([Supertonic 3](https://huggingface.co/Supertone/supertonic-3), run by
  [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)). They speak 31 languages and run on the
  phone itself: the text they read never leaves the device. They aren't inside the app, to keep
  it small: the first time you listen, Jacket offers to download the voice your book needs, once,
  from GitHub (145 MB for the 31 languages, 32 MB for the Brazilian voice), and your phone's own
  voice reads meanwhile, so listening never waits. On mobile data it says the size and asks
  first. After that the voices work with no internet. A book is read in its own language, and
  where the natural voices don't know a language (Chinese, for now) the phone's own voice reads
  instead. Pick a voice in Settings or on the player, with a button to hear each one first; the
  same screen downloads, cancels or removes each set of voices.
- **Brazilian voices for Brazilian readers.** Portuguese books are read with a Brazilian accent,
  starting on Sofia. There is also Caio, a smaller download, made from recordings a volunteer gave
  to the public domain. For Caio, Jacket works out the sounds itself, by the rules of Brazilian
  speech: where the stress falls, open and closed vowels, "ti" and "di", the r of "rato" and of
  "carro". Numbers, dates, money and abbreviations are read out in full ("R$ 20,50" is "vinte
  reais e cinquenta centavos"), and books in the old spelling ("elle", "theatro", "titulo") are
  read as they are said today.
- **Pauses where a reader would breathe.** A comma, a full stop, a question, a line of dialogue
  and a new paragraph each get a pause of their own length.
- **Ready before you press play.** While the phone charges, the voice prepares the next hours of
  the book you're listening to, at its best quality, so that listening later takes less from the
  battery. It's kept on the phone and goes as you hear it; one switch turns it off.
- **Google's cloud voices, if you want them.** Add a Google Cloud key of your own and Google's
  Chirp 3: HD voices can read your books. Each sentence is then sent to Google, and Google bills
  your account beyond its free monthly characters, so it's off until you add a key, it says so
  first, and it stops at the free amount unless you decide otherwise. With no connection, a voice
  on the phone reads on.
- **Audiobook mode** for EPUB and text. The sentence being read is highlighted, and each word
  turns from soft gray to full ink (full white in dark mode) as it's spoken. The page turns
  itself to follow, and reading carries on into the next chapter. Sentences are made a little
  ahead of the voice, so there are no gaps between them, and a change of speed is heard at once.
- **Reading and listening are the same page.** Starting or stopping read-aloud never moves or
  re-flows the text. The reader's toolbar turns into the player where it sits, then tucks into a
  mini player in the footer line: play and pause, who is reading, and the time left in the
  chapter. A tap brings the full controls back; they step aside again by themselves, sooner when
  they would cover the line being read. When you stop, the sentence the voice had reached stays
  highlighted for a moment, so you see where you are.
- **Any phone's voice works too:** the phone's text-to-speech is always there, and is what a
  phone short on memory starts with. If a phone can't keep up with a natural voice, the player
  says so and offers the change.
- Read-aloud keeps going with the screen off, with controls on the lock screen, in the
  notification shade and on headphones. Play on your headphones, the notification or the widget
  carries on with the book you were listening to, even when Jacket isn't open. A sleep timer stops it after 15, 30 or 60 minutes, after
  any length you set, or at the end of the chapter.
- Play/pause, skip by sentence, skip to the next or previous chapter,
  and 0.5× to 3× speed. After a pause of a couple of minutes it picks up a sentence back, so you
  find the thread. A ringing call or a spoken direction pauses it and it carries on afterwards;
  music or a video from another app, or headphones coming out, pause it until you press play.
- **Say it this way:** select a name the voice gets wrong and write it the way it sounds
  ("Hermione" as "her-MY-oh-nee"), for that book or for every book, and hear it before you save.
  It works with every voice, and the words still light up on the page as they're spoken. The small
  numbers that point to footnotes are skipped when a book is read aloud (there's a switch).

### For every reader
- **TalkBack:** the reader's controls stay put under a screen reader, the line under the page
  says where you are and offers next and previous page, and the place slider speaks the percent
  and chapter. Brightness and warmth have sliders as well as edge swipes, and the folded cover and
  the widgets each read as one clear phrase.
- **Keyboard alone:** Tab reaches the controls, Enter does what a tap on the page does, Escape
  hands the keys back to the page.
- **Large text:** pages lay out at the largest system font and display size, and text in the
  reader goes up to 300%. Text colours meet WCAG AA contrast in every page colour.

### In your language
English, Spanish, Brazilian Portuguese, French, Italian, German, Dutch, Polish, Russian, Ukrainian,
Turkish, Arabic (right to left), Hindi, Indonesian, Japanese, Korean, and Simplified and Traditional
Chinese. Android 13+ lets you pick Jacket's language on its own in system settings. Translations
are a first pass; corrections from native speakers are welcome (`app/src/main/res/values-*/`).

### Your library
- **Watched folder:** pick a folder once in Settings, and new books in it are added whenever
  Jacket opens.
- **No duplicates:** adding a file that's already in your library, even under another name,
  tells you it's there instead of making a second copy.
- **Your book, one tap away:** a bar beside the + holds the book you're reading. Tap it to read on,
  or its round button to listen; the ring around it is how far you are. While the voice reads with
  the book shut, the bar is its player.
- **Reading time and streak:** the days you've read in a row and your week, day by day, at the top
  of the library; on an open foldable or a tablet, also the books you finished and your year (off
  in Settings if you'd rather not count). Tap it for "Your reading": this week, this month and this
  year, a calendar of the days you read, and the books you finished.
- **Shortcuts:** long-press Jacket's icon for the book you're reading, the one before it, and
  "Listen".
- **What's playing:** a book being read aloud shows a small moving mark on its cover, and a mini
  player sits at the foot of the shelves: back a sentence, pause, stop, or a tap to open the page
  the voice is on.

### An open foldable
- **The library across both halves:** your reading along the top, and the shelves with the whole
  width below it, six covers to a row on most. No cover or button lies on the crease, and the bar
  with your book keeps to one half.
- **Settings in two panes, parted at the fold:** the groups on one half, the one you chose on the
  other. Drag the handle between them to give either side more room: it settles on the crease when
  let go near it, and a double tap sends it back there. Held half-open, the panes stay on either
  side of the crease.
- **Sheets beside the page, not over it:** text settings, contents, notes and voices open on the
  far half, so the page is there to see while its type size changes. Tablets and phones on their
  side get the same.

### Your data
- **Backup:** Settings › Backup saves your books list, places, bookmarks, highlights and settings
  to a file you choose (not the book files). Restore it on a new phone, then add the books again:
  each one finds its place and notes. Android's own device backup keeps the same data.
- **Catch up between devices:** on each device, pick a folder that your sync app (Google Drive and
  others) keeps in step. When another device is further on in a book, Jacket offers to go there;
  bookmarks, highlights, notes and collections carry over. Jacket itself sends nothing: it only
  reads and writes a file in that folder, and the sync app does the rest.

### The cover, where people can see it

| Device | How the cover appears |
| --- | --- |
| Book-style foldables (Pixel Fold line, others where supported) | **Full-screen on the outer display while you read inside**, using Jetpack WindowManager's dual-screen mode (`WindowAreaController`, `OPERATION_PRESENT_ON_AREA`). Optionally, a strip along the bottom follows the book: the chapter as a wave over a line for the whole book, a turning badge and a running wave while it's read aloud, a badge that grows points through the last tenth, a check and the date once finished. After 30 seconds it steps back to an ambient state: a small dim cover on black with a ring and a number. With *Cover when closed* on, the same cover takes the screen when you fold the phone shut on an open book; if it's being read aloud, a tap brings up the sentence being spoken and the player. |
| Galaxy Z Flip | A **Flex Window widget**: the Glance widget declares Samsung's `display="sub_screen"` meta-data. Add it under *Settings › Cover screen › Widgets*. The default *Jacket* style fills the cover screen with the cover; while a book is read aloud it adds play, skip by sentence and a sleep timer. |
| Motorola Razr | Open Jacket on the external display. The UI adapts to small, square windows. |
| Any phone or tablet | The same widget, on the home screen. |

### Material 3 Expressive
- Opening a book: the library recedes, the cover flies in, breathes while the first page
  loads, then swings open on its spine as the page grows to fill the screen. Closing folds the
  page back into the cover, which flies home to its exact spot. Predictive back drives the
  same fold as you swipe.
- Settings show a live preview of your cover screen, drawn by the outer screen's own code and
  walking through a book's stages, and of each widget style.
- A welcome before your first book, four short pages with moving pictures. A phone that folds
  is shown the cover on its outer screen; any other phone starts with reading and listening and
  is never told about a screen it doesn't have. One page sets the page colour, typeface, page
  turn and voice; the last offers your own books or a sample to try at once (*The Time Machine*,
  which comes with the app).
- The reading toolbar morphs into the player and back: each button turns into its counterpart
  where it stands, and the text button becomes play. The play button morphs into a slowly
  turning cookie while it reads; on the tabletop desk and the closed cover it sits over a wavy
  progress line that goes flat when paused. The bookmark ribbon drops in with a bounce, and
  finishing a book gets a small celebration.
- Covers squash on press, re-sorting springs the grid into place, and the add button tucks away
  as you scroll.
- Connected button groups, segmented lists, wavy progress, a floating toolbar with its own
  action button, shape-morphing loading indicators, and a large collapsing settings header.
- Haptics throughout: page turns tick, the scrubber ticks as it crosses each chapter, sliders
  tick per step, toggles click, and long-presses rumble. All of it follows the system's touch-feedback setting.
- Colors come from the cover of the book you last read (Palette picks the seed; the tonal
  roles are built in OKLCH). Turn that off in Settings to use your phone's palette.

## Privacy

Read the [privacy policy](https://usefriendly.app/products/jacket/privacy/) (its source is
[PRIVACY.md](PRIVACY.md)).

Your books and your reading stay on the device. Jacket uses the internet for two things, each
when you ask:

- **Downloading a natural voice** from Jacket's own release on GitHub, once
  ([`voice/VoiceDownload.kt`](app/src/main/java/io/github/friendlyglobal/jacket/voice/VoiceDownload.kt)).
  GitHub sees your IP address, as with any download; nothing about you or your books is sent. The
  downloaded voices speak on the phone itself.
- **Google's cloud voices**, only for someone who adds a Google Cloud key of their own
  ([`voice/CloudSpeech.kt`](app/src/main/java/io/github/friendlyglobal/jacket/voice/CloudSpeech.kt)).
  Google is sent the sentences they read, with that key; not the book's title or file.

A test fails the build if anything else in Jacket opens a connection. The books you open can't
reach the network: their pages are kept offline.

## Building

Requirements: JDK 17+ (Android Studio's bundled JDK works) and the Android SDK with platform 37.

```sh
./gradlew :app:assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

The first build downloads the voice engine (about 40 MB) from sherpa-onnx's GitHub releases and
checks it against a SHA-256 checksum pinned in `app/build.gradle.kts`. The natural voices aren't
part of the build: the app downloads them from the
[`voices-1`](https://github.com/friendlyglobal/jacket/releases/tag/voices-1) release, and keeps a
file only if its size and SHA-256 are the ones in `app/src/main/assets/voices/catalog.json`.
`./gradlew :app:checkVoiceCatalog` makes those files again from sherpa-onnx's releases (about
200 MB, in two archives kept in `.gradle/voices/`) and fails if any differs from the catalog. The
Brazilian voice is fetched at full size and its weights are stored at half size by the build (the
ready-made 8-bit version is smaller, but hisses). To build with the voices inside the app, for
working with no network, add `-PjacketVoicesInApk=true`. The APK runs on any phone (64-bit and
32-bit ARM, and x86-64 for emulators and Chromebooks).

Stack: AGP 9.5, Kotlin 2.4, Jetpack Compose (BOM 2026.09) with Material 3 1.5, WindowManager 1.5,
Glance 1.2, Readium kotlin-toolkit 3.4, sherpa-onnx 2.0 with Supertonic 3 voices and a Brazilian
Piper voice. Min SDK 26.

### Trying both welcomes on one device

Debug builds can be told what kind of phone to behave as, whatever they run on:

```sh
adb shell pm clear app.usefriendly.jacket
adb shell am start -n app.usefriendly.jacket/io.github.friendlyglobal.jacket.MainActivity --es jacket.device phone
# or: --es jacket.device foldable, or --es jacket.device auto to go back to what the device is
```

### Trying the outer display without a foldable

Android Studio's **Pixel 9 Pro Fold** emulator supports dual-screen mode. Unfold it, open a book,
and use the emulator's extended controls to view the rear display.

## Project layout

```
app/src/main/java/io/github/friendlyglobal/jacket/
├── data/        Book model, JSON-backed library, settings
├── importer/    EPUB / PDF / FB2 / CBZ / TXT import: metadata, covers, title cards
├── reader/      Reader screen, EPUB on Readium, per-format views, read-aloud, reading controls
├── outer/       Outer-display session (WindowAreaController) and the cover shown on it
├── voice/       Natural voices: the engine, sentence look-ahead, gapless audio, word timing
│   └── ptbr/    Brazilian Portuguese: spelling to sounds, numbers and abbreviations, old spelling
├── widget/      Glance widget (home screen and Galaxy Z Flip Flex Window)
└── ui/          Theme (cover-seeded color), home, settings, voices, motion and haptics helpers
app/src/main/assets/voices/  The catalog of natural voices (their models are fetched by the build)
app/src/main/assets/sample/  The sample book
app/src/main/assets/fonts/   Bundled reading fonts and their licenses
app/src/main/assets/licenses/ Third-party license texts
docs/concept.html            The interactive design concept the app started from
```

## Roadmap

The details, the reasons and the size of each item are in [docs/roadmap.md](docs/roadmap.md).

**Next**
- Android Auto (waiting for Google Play, since Auto apps have their own review)

Kindle, Google Play Books and other stores don't expose what you're reading, and DRM-protected
files can't be opened. Jacket won't try to work around either.

## Contributing

Issues and pull requests are welcome. If you own a foldable, the most useful thing you can do
right now is install a test build and report how the outer screen and the cover-screen widget
behave on your device.

## License

Jacket is licensed under the [Apache License 2.0](LICENSE).
EPUB rendering and read-aloud use the [Readium kotlin-toolkit](https://github.com/readium/kotlin-toolkit),
© Readium Foundation, under the BSD 3-Clause license (text in `app/src/main/assets/licenses/`).
Literata and Atkinson Hyperlegible are licensed under the SIL Open Font License 1.1; their license
texts ship next to the font files in `app/src/main/assets/fonts/`. OpenDyslexic (OFL) is bundled
with Readium.

The natural voices are run by [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) (Apache-2.0,
© Xiaomi Corporation; version 2 has no GPL parts) on ONNX Runtime (MIT). The voices themselves are
[Supertonic 3](https://huggingface.co/Supertone/supertonic-3), © Supertone Inc., under the
[OpenRAIL-M](app/src/main/assets/licenses/OpenRAIL-M.txt) licence: free to use and to redistribute,
commercially too, on condition that its use restrictions are passed on (they forbid, among other
things, passing a voice off as a real person). That licence covers the voice models only, not
Jacket's code. The Brazilian voice is [Piper](https://huggingface.co/rhasspy/piper-voices)'s
"cadu" (MIT), taught from recordings a volunteer gave to the public domain
([CC0](https://github.com/OHF-Voice/voice-datasets)); Jacket's build stores its weights as 16-bit
numbers, and tidies its silences as it plays (`voice/SpeechCleanup.kt`). It is given sounds rather than letters, and
Jacket writes those itself (`voice/ptbr`, Apache-2.0 like the rest of the app, written from the
grammar of the language): the GPL-licensed espeak-ng that such voices usually need is not used and
not shipped. The sample book, *The Time Machine* by H. G. Wells, is the
[Standard Ebooks](https://standardebooks.org/ebooks/h-g-wells/the-time-machine) edition: the text
is in the public domain in the United States and in countries where copyright lasts 70 years or
less after the author's death, and the edition's own work is dedicated to the public domain (CC0).
Every licence is in the app, under Settings › Open-source licenses.
