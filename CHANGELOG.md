# Changelog

All notable changes to read.me are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and read.me uses
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

read.me is a rebranded fork of PilcrowMD by pleree (GPL-3.0-or-later); its
version history starts at 1.0.0 below. Upstream PilcrowMD releases are not
read.me releases and are not listed here.

## [Unreleased]

## [1.0.8] - 2026-12-31

- My folders now shows every file read.me can open, not only
  Markdown: HTML, CSV, TXT and code files appear in their folders,
  each with its own icon, and open with a tap.
- Home is cleaner: the permanent red error line and the supports
  footer are gone. If a file truly cannot open, a short message
  shows and disappears. A remembered file that no longer opens is
  forgotten quietly instead of showing an error at start.

## [1.0.7] - 2026-12-30

- CSV and TSV files now open in read.me straight from your file
  manager, whatever label it puts on them, and from the share sheet
  too. They open as a beautiful table with a clear header row,
  light grid lines and numbers lined up, with a Raw view for the
  source.
- The editor now colours code syntax as you type, so code is easier
  to read while you write.
- HTML files get a cleaner top bar, with handy shortcuts for the
  things you do most.
- Find and replace helps you change text across a file without
  hunting for every match by hand.

## [1.0.6] - 2026-12-29

- Code, CSV and plain-text files now open directly in read.me: tap an
  HTML, CSS, JavaScript, TypeScript, Python, Java, Kotlin, C/C++, C#,
  PHP, Ruby, Go, Rust, Swift, SQL, JSON, XML, YAML, TOML, shell, INI,
  Dockerfile, Gradle, log, TXT or CSV/TSV file in any file manager and
  it opens here, with full colour syntax highlighting, line numbers,
  wrap toggle, copy-all, font size and in-file search. Very large
  files show a capped preview with a clear notice.
- CSV and TSV files open as a table with a sticky header row, with a
  Raw view for the source. Quoted fields with commas and newlines are
  handled.
- HTML files get a Preview beside the code: an offline in-app preview
  (JavaScript off until you turn it on, no remote loads) and a Browser
  button that opens the file in your default browser. Linked files
  beside the HTML load when Android allows access to them; a browser
  may block local linked files.

## [1.0.5] - 2026-12-19

- Code blocks with no language that clearly contain JSON — for example
  API specification blocks with `Endpoint:` and `Body:` labels around a
  JSON object — are now coloured like JSON instead of plain monochrome.
  Blocks labelled with a language (including `text`) and ordinary prose
  blocks are unchanged.

## [1.0.4] - 2026-12-19

- Table-of-contents links now show a small Jump bar: tap a contents
  link, then tap Jump to go straight to that section, highlighted on
  arrival. Links whose anchor does not exactly match a heading (for
  example a contents entry that drops a "SECTION 1:" prefix) are
  matched forgivingly, and a link that names no section says so
  instead of doing nothing.

## [1.0.3] - 2026-12-16

- Deep blue is gone. The brand is now the logo's own colours everywhere:
  charcoal, cream page and the coral dot — splash, launcher icon,
  wordmark dot, buttons and accents in every theme.

## [1.0.2] - 2026-12-16

- The loading animation is back: markdown lines morph into the read.me
  logo when the app opens from the launcher. The first frame is always
  visible, so the splash is never a blank screen, and opening a file
  still goes straight to the document with no delay.
- Contact links no longer show a direct email address anywhere: use
  GitHub issues or X instead.

## [1.0.1] - 2026-12-16

- Fixed the blank blue screen when opening a file: the splash no longer
  holds on screen and shows the read.me logo while the app loads.
- Save a copy now offers both formats in the menu: Markdown (.md) and
  plain text (.txt), whatever type the open file is.

## [1.0.0] - 2026-12-16

First release of read.me: the PilcrowMD Markdown reader (upstream v1.1.6)
rebranded, with a new name, a new package (`io.github.sudiptokumar.readme`)
and new contact links. The reading and editing behaviour is upstream's.

- Native GitHub-Flavored Markdown rendering: headings, lists, task lists,
  blockquotes, tables, fenced code with syntax highlighting, links, and
  pictures stored with the note.
- LaTeX math (inline and block) and offline Mermaid diagrams.
- Reader and source editor with Markdown highlighting, line numbers and
  soft wrap; in-document search; contents panel; notes folders with
  links between notes.
- Crash recovery, atomic saves and round-trip fidelity: saving writes back
  exactly what you wrote.
- Three themes (dark, AMOLED, warm-cream light), eight languages, PDF export.
- Private by design: no ads, no account, no analytics, no internet permission.
- Contact links updated: email, GitHub issues, X, portfolio and
  Buy Me a Coffee (Settings → Feedback).

[Unreleased]: https://github.com/SudiptoKumar/read.me/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/SudiptoKumar/read.me/releases/tag/v1.0.0
