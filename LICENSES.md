# Licenses

## This app

read.me is free software under the **GNU General Public License v3.0 or later
(GPL-3.0-or-later)** — see [LICENSE](LICENSE) — with the additional permission
for EPL-2.0 libraries in [LICENSE-EXCEPTION](LICENSE-EXCEPTION).

read.me is a rebranded fork of **PilcrowMD** by **pleree**
(Copyright (C) 2026 pleree), also GPL-3.0-or-later. Rebrand and changes:
Copyright (C) 2026 Sudipto Kumar.

## Bundled and curated components

The components below are bundled with the app (fonts, grammars, scripts) or
curated by hand. Their license texts ship in the app under
`app/src/main/assets/licenses/` and are shown in-app under
**Settings → About → Open source licenses**. The `licenses/` directory in this
repository holds the corresponding license texts for distribution review.

| Component | License | Notice file (in app assets) |
|---|---|---|
| Shell TextMate Grammar (better-shell-syntax) | MIT | licenses/MIT-Shell-Grammar.txt |
| TypeScript TextMate Grammar | MIT | licenses/MIT-TypeScript-Grammar.txt |
| Rust TextMate Grammar (rust-syntax) | MIT | licenses/MIT-Rust-Grammar.txt |
| Ruby TextMate Grammar (ruby-lsp) | MIT | licenses/MIT-Ruby-Grammar.txt |
| PowerShell TextMate Grammar (EditorSyntax) | MIT | licenses/MIT-PowerShell-Grammar.txt |
| Batch File TextMate Grammar (language-batchfile) | MIT | licenses/MIT-Batch-Grammar.txt |
| Julia TextMate Grammar (atom-language-julia) | MIT | licenses/MIT-Julia-Grammar.txt |
| Dockerfile TextMate Grammar (moby) | Apache-2.0 AND MIT | licenses/Apache-Docker-Grammar.txt |
| GraphQL TextMate Grammar (graphiql) | MIT | licenses/MIT-GraphQL-Grammar.txt |
| HTTP TextMate Grammar (REST Client) | MIT | licenses/MIT-HTTP-Grammar.txt |
| CSV and TSV TextMate Grammars (Rainbow CSV) | MIT | licenses/MIT-CSV-Grammar.txt |
| Regular Expression TextMate Grammar (MagicPython) | MIT | licenses/MIT-Regex-Grammar.txt |
| TOML TextMate Grammar (Taplo) | MIT AND MPL-2.0 | licenses/MIT-MPL-TOML-Grammar.txt |
| R TextMate Grammar (vscode-R-syntax) | MIT AND TextMate Bundle License | licenses/MIT-TMBundle-R-Grammar.txt |
| PHP TextMate Grammar (language-php) | MIT AND TextMate Bundle License | licenses/MIT-TMBundle-PHP-Grammar.txt |
| INI TextMate Grammar (ini.tmbundle) | MIT AND TextMate Bundle License | licenses/MIT-TMBundle-INI-Grammar.txt |
| Lua TextMate Grammar (lua.tmbundle) | MIT AND TextMate Bundle License | licenses/MIT-TMBundle-Lua-Grammar.txt |
| Perl TextMate Grammar (perl.tmbundle) | MIT AND TextMate Bundle License | licenses/MIT-TMBundle-Perl-Grammar.txt |
| JSON with Comments TextMate Grammar (vscode-JSON.tmLanguage) | MIT AND TextMate Bundle License | licenses/MIT-TMBundle-JSONC-Grammar.txt |
| Source Serif 4 | OFL-1.1 | — |
| JetBrains Mono | OFL-1.1 | — |
| IBM Plex Mono | OFL-1.1 | — |
| Merriweather | OFL-1.1 | — |
| Atkinson Hyperlegible | OFL-1.1 | — |
| Pilcrow Math Text Greek and Cyrillic (subset of CMU Serif) | OFL-1.1 | licenses/OFL-PilcrowMathText.txt |
| VSCode Markdown TextMate Grammar | MIT | — |
| Mermaid | MIT | licenses/MIT-Mermaid.txt (fetched at build time) |
| Emoji shortcode names (gemoji) | MIT | licenses/MIT-Gemoji.txt |

## Library dependencies

The full runtime dependency inventory (AndroidX, Compose, Markwon, Sora
Editor, JLatexMath and the rest) is generated from the build itself, so it
cannot drift from what actually ships:

- In the app: **Settings → About → Open source licenses** lists every
  dependency with its version and license.
- From source: `./gradlew :app:licenseReleaseReport` writes the inventory to
  `app/build/reports/licenses/` (the JSON form is bundled into the APK).

One correction the generated data needs: `language-textmate`'s POM names
LGPL-2.1, but its Eclipse TM4E code is EPL-2.0; the app shows EPL-2.0 for it
(see `EPL_RELICENSED` in `LicensesScreen.kt`), and the GPLv3 section 7
additional permission in [LICENSE-EXCEPTION](LICENSE-EXCEPTION) covers
combining with those EPL-2.0 libraries.
