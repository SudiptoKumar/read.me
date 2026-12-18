<div align="center">

<img src=".github/assets/logo.png" alt="read.me logo" width="128" height="128" />

# read.me

**A beautiful, reliable, private Markdown reader for Android.**

Open any Markdown file and read it the way it was meant to look — native rendering,
no WebView for your text, no ads, no tracking, and no internet permission at all.

**Install:** download the APK from [GitHub Releases](https://github.com/SudiptoKumar/read.me/releases),
or build it yourself (below).

[![CI](https://github.com/SudiptoKumar/read.me/actions/workflows/ci.yml/badge.svg)](https://github.com/SudiptoKumar/read.me/actions/workflows/ci.yml)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Platform: Android 8.0+](https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84.svg?logo=android&logoColor=white)](#build--run)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF.svg?logo=kotlin&logoColor=white)](#tech-stack)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4.svg?logo=jetpackcompose&logoColor=white)](#tech-stack)

</div>

---

## What & why

The web is full of Markdown – LLM answers, READMEs, notes, technical docs – and most Android apps
render it in a WebView wrapped in ads and trackers. read.me takes the opposite approach.

read.me renders Markdown **natively** – no WebView for your text, no network calls to read your
files, and no internet permission at all. The result is fast, typographically careful rendering of
full GitHub-Flavored Markdown (tables, code, math, task lists, frontmatter) with a reading experience
that looks designed rather than dumped.

- **Beautiful.** Serif body type, real syntax highlighting, rendered LaTeX, and a calm dark theme
  (with a warm-cream light theme) built from an exact design-token system.
- **Reliable.** Atomic saves that never truncate your file, round-trip fidelity that preserves
  your line endings and frontmatter (a file with mixed line endings is written back uniformly in
  its dominant style), and a renderer that degrades gracefully instead of crashing on syntax it
  doesn't support.
- **Private.** Files are read through Android's Storage Access Framework and stay on your device.
  No accounts, no ads, no analytics, no telemetry, no crash reporting, and no internet permission:
  the app cannot connect to the internet. Free software under the GPL.

## Features

- **Full GitHub-Flavored Markdown** – headings, emphasis, lists, task lists, blockquotes, tables,
  fenced code, thematic breaks, links, and pictures stored with the note (web pictures are not downloaded).
- **Native syntax highlighting** for fenced code blocks, with a one-tap copy button.
- **LaTeX math** – inline (`$…$` or `$$…$$`) and block `$$…$$`, rendered as crisp native bitmaps
  (no WebView). Single-`$` parsing is currency-aware, so `$5 and $10` stays plain text.
- **Reader + source editor** – toggle between a polished reader and a real code editor with
  Markdown highlighting, a line-number gutter, and soft wrap.
- **In-document search** with match highlighting and next/previous navigation.
- **Contents** panel generated from your headings, with tap-to-jump.
- **Notes folders** – add a folder of notes and browse it in My folders; new or changed notes are
  marked until you open them. Browsing never changes, renames or deletes your files.
- **Links between notes** – in a notes folder, tap a link to another note to open it (at its
  heading, if the link names one) and press Back to return.
- **Full-screen reading** – an optional switch hides the top bar, status bar and navigation bar while
  you read; swipe in from the edge to bring them back.
- **Open file name** – a small line above the text names the open file, and for a note inside a
  folder you added, the folders it sits in.
- **YAML frontmatter** rendered as a tidy metadata card.
- **Export to PDF** – paginated and print-styled, on white pages.
- **Three themes** – a default dark theme, a true-black AMOLED theme and a warm-cream light theme.
- **Per-file memory** – reopens your last file at the position you left it; keeps a recents list.
- **Crash recovery** – while you type, a private copy of your edits is kept on the phone; if the app
  is closed or crashes before you save, it offers to put your text back the next time you open the
  file.
- **Adjustable type** – independent font scaling for reader and editor.
- **Eight languages** – English, German, French, Spanish, Chinese (Simplified), Italian, Ukrainian and
  Hindi. Pick one under Settings, Language, or let the app follow your phone.
- **Mermaid diagrams, offline** – drawn on the phone, following the app's theme, and in
  PDF exports too. Nothing is sent anywhere. See [why there is a WebView](#why-there-is-a-webview-and-only-one).
- **Graceful by design** – unsupported syntax, and any diagram that cannot be drawn, degrade to
  readable code blocks rather than breaking the page.
- **Offline & ad-free** – minimum Android 8.0, no internet permission.

## Screenshots

| n headings in the dark theme | b callouts in the dark theme | rs screen with notes folders |
| :---: | :---: | :---: |
| <img src=".github/assets/screenshot-reader-dark.png" alt="read.me rendering Markdown headings in the dark theme" width="220" /> | <img src=".github/assets/screenshot-callouts-dark.png" alt="read.me rendering GitHub callouts in the dark theme" width="220" /> | <img src=".github/assets/screenshot-folders-dark.png" alt="read.me My folders screen with notes folders" width="220" /> |

## How it works

1. **Open a file** — pick any `.md` file, or add a whole folder of notes.
2. **Read** — full GitHub-Flavored Markdown rendered natively: tables, code, math,
   task lists, frontmatter and Mermaid diagrams, all offline.
3. **Edit** — switch to the source editor with highlighting and line numbers;
   saves are atomic and never truncate your file.
4. **Export** — share a paginated, print-styled PDF when you need one.

## Privacy and safety

- **No internet permission** — the app cannot connect to the internet.
- Files are read through Android's Storage Access Framework and stay on your device.
- No accounts, no ads, no analytics, no telemetry, no crash reporting.
- Crash recovery keeps a private on-device copy of unsaved edits, only for you.

## Architecture overview

read.me is a single-activity Jetpack Compose app following **Clean Architecture + MVVM** with
unidirectional data flow and strict layer boundaries:

- **UI (Compose)** is passive and state-driven – no business logic, colors only from design tokens.
- **State (`MarkdownViewModel`)** exposes UI state as `StateFlow` and orchestrates everything; it
  never does I/O or parsing directly.
- **Domain** holds pure-Kotlin parsing and search use cases – testable with no emulator.
- **Data** hides file I/O and persistence behind interfaces (`FileRepository` over the Storage
  Access Framework; `StorageManager` over Jetpack DataStore).

Dependencies are wired through a single hand-written composition root (a manual `AppContainer`), and
Markdown is rendered to native views with [Markwon](https://github.com/noties/Markwon) – **never a
WebView**. The one exception is the Mermaid diagram engine, below. The four Essential Safeguards (no
data loss, round-trip fidelity, crash-free rendering, design-token fidelity) are enforced in code and
protected by tests.

**→ Full details in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).**

### Why there is a WebView (and only one)

Mermaid diagrams need a real browser layout engine to measure text and place shapes. No native
Android Mermaid engine covers its ~20 diagram types, and porting one would be a permanent chase. So
read.me runs the official Mermaid library (mermaid.js 11.17.2, MIT licence), bundled inside the
app, in a hidden WebView (Android's built-in browser component). It is used only to turn the text of
a ```` ```mermaid ```` block into a picture. The picture is shown in the normal native reader. The
WebView is never shown on screen, and you never see, scroll or touch it. Everything else is native,
and the editor is untouched.

What that WebView can do: run the bundled Mermaid script on the diagram text from the open document,
and return a picture. Nothing else.

What it cannot do:

- **No network.** Network loads are blocked, every request other than the drawing page and its bundled
  Mermaid script (both served from inside the app) is refused, and the app has no INTERNET permission at all, so Android itself refuses any connection.
- **No files.** No file access, no `content://` access, no access to other documents or app storage.
- **No way into the app.** There is no JavaScript bridge; the page cannot call any app code. The app
  only reads back the finished picture.
- **No navigation and no pop-up windows.** Mermaid runs in its "strict" security mode (labels
  sanitised, click handlers off).

Each diagram has an 8-second time limit. A diagram that is broken, unsupported or too slow is shown
as its source in a normal code block, with the caption "Diagram could not be drawn. Showing its
source." If the device's WebView is missing or disabled, every diagram shows as source. The app never
crashes on a diagram.

The Mermaid script is not stored in this repository. The build downloads the exact npm package
`mermaid@11.17.2` and refuses it unless its SHA-256 matches a pinned value (see `app/build.gradle.kts`,
section "Offline Mermaid"). It adds about 1 MB to the download.

## Build & run

**Requirements:** JDK 21, Android SDK with API 36, and `minSdk` 26 (Android 8.0) for the target
device. The Gradle wrapper pins the build tooling – no global Gradle install needed.

```bash
git clone https://github.com/SudiptoKumar/read.me.git
cd read.me

# Build the debug APK
./gradlew clean assembleDebug

# Install to a connected device / emulator
./gradlew installDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

> **Build from `clean` for any result you intend to trust.** read.me pins Kotlin to 2.3.10 to match
> the metadata version of its editor dependency (Sora `editor-bom:0.24.5`). That toolchain carries a
> known incremental-compiler quirk: it can cache a stale state and report phantom `Unresolved
> reference` errors on code that compiles cleanly from scratch – a false *negative* (green turned
> red), never a false pass. A from-scratch build is therefore the source of truth, and CI runs
> `clean` first so it never trusts a poisoned cache.

## Testing & quality

[CI](.github/workflows/ci.yml) runs on every push and pull request: from a clean build it runs the
unit tests and builds the debug APK.

```bash
./gradlew clean
./gradlew testDebugUnitTest assembleDebug
```

The fuller local gate also checks style (ktlint), static analysis (detekt), the Roborazzi
visual-regression goldens and the release variant:

```bash
./gradlew clean
./gradlew assembleDebug ktlintCheck detekt testDebugUnitTest verifyRoborazziDebug bundleRelease lintRelease --rerun-tasks
```

- **Unit tests** cover the critical paths, including the
  Essential Safeguards: crash-safe save with process-death recovery from a durable write-ahead log
  (`LocalFileRepositoryAtomicSaveTest`), LF/CRLF round-trip fidelity
  (`MarkdownViewModelLineEndingTest`), and a ~5,000-line document renders without crashing
  (`MarkwonRendererLargeFileTest`).
- **Visual-regression goldens** via [Roborazzi](https://github.com/takahirom/roborazzi) – every
  Markdown sample × 3 font scales × Dark and Light, each sample in AMOLED, plus the Welcome, search
  and Settings screens, rendered under Robolectric and pinned to a fixed device config. Any layout or typography drift
  fails the build.
- **Static analysis & style** – [ktlint](https://github.com/JLLeitschuh/ktlint-gradle) and
  [detekt](https://github.com/detekt/detekt), both baselined.
- **License diligence** – bundled components are tracked in
  [LICENSES.md](LICENSES.md) and surfaced in-app, and verified compatible with GPL-3.0-or-later as a
  combined work.

## Tech stack

- **Language** — Kotlin 2.3
- **UI** — Jetpack Compose (Material 3)
- **Architecture** — Clean Architecture + MVVM + UDF, manual DI
- **Async** — Coroutines & Flow
- **Markdown rendering** — [Markwon](https://github.com/noties/Markwon) (native, no WebView)
- **Syntax highlighting** — [Prism4j](https://github.com/noties/Prism4j)
- **Math** — JLatexMath (via Markwon)
- **Code editor** — [Sora Editor](https://github.com/Rosemoe/sora-editor)
- **Persistence** — Jetpack DataStore (Preferences)
- **File access** — Storage Access Framework
- **Testing** — JUnit, Robolectric, [Roborazzi](https://github.com/takahirom/roborazzi), MockK
- **Fonts** — [Source Serif 4](https://github.com/adobe-fonts/source-serif) & [JetBrains Mono](https://github.com/JetBrains/JetBrainsMono) (OFL)


## Project structure

```text
app/        Android app — Compose UI, ViewModel, Markdown rendering
assets/     Logo and brand assets
docs/       Test packs and documentation
fastlane/   Store listing metadata
```

## Author

**Sudipto Kumar (Karn)**

[Portfolio](https://sudiptokumar.vercel.app) · [GitHub](https://github.com/SudiptoKumar) · [LinkedIn](https://www.linkedin.com/in/sudipto-kumar) · [Support](https://buymeacoffee.com/sudiptokumar)

## Roadmap

read.me v1 is intentionally focused – read and edit Markdown beautifully and safely, offline.
Directions under consideration for future releases:

- Additional export targets and richer print options.
- Wider syntax coverage (footnotes, definition lists).

Nothing here is a commitment; the v1 safeguards and native-only constraint always come first.

## Contributing

Bug reports, feature ideas, reproductions and design feedback are very welcome – please
[open an issue](https://github.com/SudiptoKumar/read.me/issues/new/choose).
**[CONTRIBUTING.md](CONTRIBUTING.md)** is the canonical statement of what is wanted. Please also read
the **[Code of Conduct](CODE_OF_CONDUCT.md)**. Security issues should follow
**[SECURITY.md](SECURITY.md)** rather than a public issue.

## Contact

- **GitHub:** [github.com/SudiptoKumar/read.me](https://github.com/SudiptoKumar/read.me) –
  [issues](https://github.com/SudiptoKumar/read.me/issues)
- **X:** [@SudiptoKarn](https://x.com/SudiptoKarn)
- **Portfolio:** [sudiptokumar.vercel.app](https://sudiptokumar.vercel.app)
- **Support:** [Buy Me a Coffee](https://buymeacoffee.com/sudiptokumar)

## License

read.me is **free software**, licensed under the **GNU General Public License v3.0 or later
(GPL-3.0-or-later)**. It comes with **no warranty**. See [LICENSE](LICENSE) for the full text or
<https://www.gnu.org/licenses/>. The copyleft license is deliberate: it keeps read.me and its
derivatives free and open, and prevents closed-source or ad-laden clones.

read.me is GPL-3.0-or-later with an additional permission for EPL-2.0 libraries (the TextMate
grammar engine from Eclipse TM4E and the Eclipse JDT annotations); the wording is in
[LICENSE-EXCEPTION](LICENSE-EXCEPTION).

The app's own license is **distinct from** the licenses of its third-party dependencies and bundled
assets, which are documented in [LICENSES.md](LICENSES.md) and surfaced in-app under
**Settings → About → Open source licenses**.

### Attribution

read.me is a rebranded fork of **PilcrowMD** by **pleree**
(Copyright © 2026 pleree), used and redistributed under GPL-3.0-or-later.
The original copyright and license notices are kept in the source files.
Rebrand and changes: Copyright © 2026 Sudipto Kumar. PilcrowMD is not
affiliated with or endorsing this fork.

## Acknowledgements

read.me stands on excellent open-source work:

- [Markwon](https://github.com/noties/Markwon) and [Prism4j](https://github.com/noties/Prism4j) –
  native Markdown rendering and syntax highlighting.
- [Sora Editor](https://github.com/Rosemoe/sora-editor) – the native code editor.
- [JLatexMath](https://github.com/opencollab/jlatexmath) – math typesetting.
- [Roborazzi](https://github.com/takahirom/roborazzi) – screenshot testing.
- [Source Serif 4](https://github.com/adobe-fonts/source-serif) and
  [JetBrains Mono](https://github.com/JetBrains/JetBrainsMono) – the typefaces, under the SIL Open
  Font License.
