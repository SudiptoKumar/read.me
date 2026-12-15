// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.di

import android.net.Uri
import io.github.sudiptokumar.readme.domain.markdown.ReaderWords
import io.github.sudiptokumar.readme.domain.usecase.ParseMarkdownHeadingsUseCase
import io.github.sudiptokumar.readme.domain.usecase.SearchMarkdownUseCase
import io.github.sudiptokumar.readme.export.PdfExporter
import io.github.sudiptokumar.readme.rendering.MarkwonRenderer
import io.github.sudiptokumar.readme.rendering.mermaid.MermaidDiagramRenderer
import io.github.sudiptokumar.readme.repository.DraftRepository
import io.github.sudiptokumar.readme.repository.FileRepository
import io.github.sudiptokumar.readme.repository.FolderAccessRepository
import io.github.sudiptokumar.readme.repository.NoteLinkRepository
import io.github.sudiptokumar.readme.repository.NotesFolderRepository
import io.github.sudiptokumar.readme.storage.AppLanguageStore
import io.github.sudiptokumar.readme.storage.NoteMarksStore
import io.github.sudiptokumar.readme.storage.NotesFolderStore
import io.github.sudiptokumar.readme.storage.StorageManager
import kotlinx.coroutines.flow.Flow

/**
 * Composition root interface. Lazy singletons for file access, persistence, and rendering.
 * All dependencies are built from applicationContext (never Activity), so retained
 * ViewModels that hold references to these dependencies survive Activity destruction
 * (Safeguard: retained ViewModel never references an Activity).
 *
 * vNext hooks: the interface is extensible for cloud file access, remote storage,
 * and theming variants without changing ViewModel/View code.
 */
interface AppContainer {
    /** File I/O abstraction. */
    val fileRepository: FileRepository

    /** Persistence abstraction. */
    val storageManager: StorageManager

    /** Unsaved edits kept between a keystroke and a save, for recovery after a kill or crash. */
    val draftRepository: DraftRepository

    /** M-93: folder grants and the relative-picture resolver. */
    val folderAccessRepository: FolderAccessRepository

    /** M-162b: the notes folders the user added, and their notes. */
    val notesFolderRepository: NotesFolderRepository

    /** M-160: links between notes in an added notes folder. */
    val noteLinkRepository: NoteLinkRepository

    /** M-162b: what the notes-folder list remembers (folders, tick, open subfolders). */
    val notesFolderStore: NotesFolderStore

    /** M-162b (M4): each document the app has just saved in place, from [fileRepository]. */
    val savedDocuments: Flow<Uri>

    /** S8-A52: each save in place as it starts, from [fileRepository]. */
    val saveStarts: Flow<Uri>

    /** M-162b: the New and Updated marks of each notes folder. */
    val noteMarksStore: NoteMarksStore

    /** The app's own language choice (languages spec D1). */
    val appLanguageStore: AppLanguageStore

    /** The words the reader paints that are not in the document (callout titles, `<details>` summary). */
    val readerWords: ReaderWords

    /** Markdown rendering engine (lazy, one instance per process). */
    val markwonRenderer: MarkwonRenderer

    /** M-70: on-device, offline Mermaid diagram drawing (lazy, one hidden WebView per process). */
    val mermaidRenderer: MermaidDiagramRenderer

    /** PDF export engine for off-screen rendering and SAF writing. */
    val pdfExporter: PdfExporter

    /** Domain UseCase for heading extraction from markdown. */
    val parseMarkdownHeadingsUseCase: ParseMarkdownHeadingsUseCase

    /** Domain UseCase for searching markdown content. */
    val searchMarkdownUseCase: SearchMarkdownUseCase

    /** App-level metadata (versionName for About card, etc.). */
    val appInfo: AppInfo

    /** How this copy was installed: Play or not, and when first (M-176, M-177). */
    val installSource: InstallSource

    /** Wall-clock time for date-gated prompts (M-177, M-174). */
    val clock: Clock
}
