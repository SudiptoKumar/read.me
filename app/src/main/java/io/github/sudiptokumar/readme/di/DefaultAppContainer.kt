// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.di

import android.content.Context
import android.net.Uri
import io.github.sudiptokumar.readme.domain.markdown.EmojiShortcodes
import io.github.sudiptokumar.readme.domain.markdown.ReaderWords
import io.github.sudiptokumar.readme.domain.usecase.ParseMarkdownHeadingsUseCase
import io.github.sudiptokumar.readme.domain.usecase.SearchMarkdownUseCase
import io.github.sudiptokumar.readme.export.PdfExporter
import io.github.sudiptokumar.readme.rendering.EmojiGlyphs
import io.github.sudiptokumar.readme.rendering.MarkwonRenderer
import io.github.sudiptokumar.readme.rendering.isReaderFormula
import io.github.sudiptokumar.readme.rendering.mermaid.MermaidDiagramRenderer
import io.github.sudiptokumar.readme.rendering.mermaid.WebViewMermaidRenderer
import io.github.sudiptokumar.readme.rendering.readerWords
import io.github.sudiptokumar.readme.repository.AssetEmojiTable
import io.github.sudiptokumar.readme.repository.DraftRepository
import io.github.sudiptokumar.readme.repository.FileRepository
import io.github.sudiptokumar.readme.repository.FolderAccessRepository
import io.github.sudiptokumar.readme.repository.LocalDraftRepository
import io.github.sudiptokumar.readme.repository.LocalFileRepository
import io.github.sudiptokumar.readme.repository.LocalFolderAccessRepository
import io.github.sudiptokumar.readme.repository.LocalNoteLinkRepository
import io.github.sudiptokumar.readme.repository.LocalNotesFolderRepository
import io.github.sudiptokumar.readme.repository.NoteLinkRepository
import io.github.sudiptokumar.readme.repository.NotesFolderRepository
import io.github.sudiptokumar.readme.repository.ProviderDocumentTree
import io.github.sudiptokumar.readme.repository.SaveReportingFileRepository
import io.github.sudiptokumar.readme.storage.AppCompatLanguageStore
import io.github.sudiptokumar.readme.storage.AppLanguageStore
import io.github.sudiptokumar.readme.storage.LocalNoteMarksStore
import io.github.sudiptokumar.readme.storage.LocalNotesFolderStore
import io.github.sudiptokumar.readme.storage.LocalStorageManager
import io.github.sudiptokumar.readme.storage.NoteMarksStore
import io.github.sudiptokumar.readme.storage.NotesFolderStore
import io.github.sudiptokumar.readme.storage.StorageManager
import kotlinx.coroutines.flow.Flow

/**
 * Default AppContainer implementation. All dependencies are built lazily from
 * the application context. Lazy singletons ensure one instance per process
 * and defer initialization until first use.
 */
class DefaultAppContainer(private val appContext: Context) : AppContainer {
    /**
     * File repository: ContentResolver-based file I/O for single-URI (v1).
     * Built from applicationContext, safe for retained ViewModels.
     */
    override val fileRepository: FileRepository by lazy { saveReporting }

    // M-162b (M4): the same repository, reporting each finished save; the save itself is unchanged.
    private val saveReporting by lazy {
        // noBackupFilesDir: durable and non-evictable, so the crash-recovery write-ahead log
        // survives storage pressure (cacheDir can be wiped by the OS) and is not cloud-backed up.
        SaveReportingFileRepository(LocalFileRepository(appContext.contentResolver, appContext.noBackupFilesDir))
    }

    // noBackupFilesDir like the save journal: excluded from Auto Backup, and Android never clears it.
    override val draftRepository: DraftRepository by lazy {
        LocalDraftRepository(appContext.noBackupFilesDir)
    }
    override val savedDocuments: Flow<Uri> get() = saveReporting.savedDocuments
    override val saveStarts: Flow<Uri> get() = saveReporting.saveStarts

    /**
     * Storage manager: DataStore persistence for preferences, scroll state, recents.
     * Built from applicationContext, safe for retained ViewModels.
     */
    override val storageManager: StorageManager by lazy {
        LocalStorageManager(appContext)
    }

    /**
     * Markdown renderer: Markwon configured once with plugins (tables, code highlighting,
     * LaTeX, frontmatter). One instance per process, reused across
     * all Preview blocks and previews (stateless renderer, state in the block entries).
     * Built from applicationContext context for theme/resource resolution, safe for retained ViewModels.
     */
    override val markwonRenderer: MarkwonRenderer by lazy {
        MarkwonRenderer(appContext, readerWords, relativeImages = folderAccessRepository, emoji = emojiShortcodes)
    }

    override val appLanguageStore: AppLanguageStore by lazy { AppCompatLanguageStore() }

    // Resolved from the application context: on Android 12 and lower a per-app language set through
    // AppCompat reaches Activity contexts only, so these words follow the system language there until
    // the words are resolved per screen (step 3 of the languages plan).
    override val readerWords: ReaderWords by lazy { readerWords(appContext.resources) }

    /**
     * M-247: the `:shortcode:` table, built once and given to both the renderer and search, so the
     * reader, the PDF and search always agree on which names paint as emoji. The asset is read on
     * first use; a name whose emoji this device's fonts cannot draw stays literal everywhere.
     */
    private val emojiShortcodes: EmojiShortcodes by lazy {
        val glyphs = EmojiGlyphs()
        EmojiShortcodes(AssetEmojiTable({ appContext.assets.open(AssetEmojiTable.ASSET_PATH) }, glyphs::canDraw))
    }

    /**
     * M-93: folder grants (Android's persisted tree grants) and the walk that turns `images/x.png`
     * in a note into a document inside a granted folder.
     */
    override val folderAccessRepository: FolderAccessRepository by lazy {
        LocalFolderAccessRepository(documentTree)
    }

    /** M-162b: the notes folders, over the same folder grants as [folderAccessRepository]. */
    override val notesFolderRepository: NotesFolderRepository by lazy {
        LocalNotesFolderRepository(documentTree, notesFolderStore, appContext.resources)
    }

    /** M-160: links between notes, over the notes folders and the same folder grants. */
    override val noteLinkRepository: NoteLinkRepository by lazy {
        LocalNoteLinkRepository(documentTree, notesFolderRepository)
    }

    override val notesFolderStore: NotesFolderStore by lazy {
        LocalNotesFolderStore(appContext)
    }

    override val noteMarksStore: NoteMarksStore by lazy {
        LocalNoteMarksStore(appContext)
    }

    private val documentTree by lazy {
        ProviderDocumentTree(appContext.contentResolver, appContext.packageManager)
    }

    /**
     * M-70: Mermaid diagrams drawn on the device, offline, in one hidden WebView used only as a
     * compiler. Built from applicationContext; the WebView itself is only created on first render.
     */
    override val mermaidRenderer: MermaidDiagramRenderer by lazy {
        WebViewMermaidRenderer(appContext)
    }

    /**
     * PDF exporter: off-screen rendering to PdfDocument with SAF write support.
     * Depends on markwonRenderer for markdown parsing and block rendering, and on mermaidRenderer to
     * draw diagrams (M-70).
     * Built once and reused for all exports.
     */
    override val pdfExporter: PdfExporter by lazy {
        PdfExporter(appContext, markwonRenderer, mermaidRenderer, folderAccessRepository)
    }

    /**
     * Domain UseCase for extracting headings and computing block offsets from markdown.
     * Stateless; encapsulates parsing logic. Built once and reused.
     */
    override val parseMarkdownHeadingsUseCase: ParseMarkdownHeadingsUseCase by lazy {
        ParseMarkdownHeadingsUseCase()
    }

    /**
     * Domain UseCase for searching markdown content: it walks the reader's own blocks (no parse of its
     * own), so it is told which of their nodes are the reader's formulas.
     * Stateless; built once and reused.
     */
    override val searchMarkdownUseCase: SearchMarkdownUseCase by lazy {
        SearchMarkdownUseCase(readerWords, emojiShortcodes, isFormula = ::isReaderFormula)
    }

    /**
     * App metadata: versionName from the APK manifest.
     * Lazy-initialized once on first access; the PackageManager call happens once per process.
     */
    override val appInfo: AppInfo by lazy {
        DefaultAppInfo(appContext)
    }

    /** Installer and first-install time, read from PackageManager by the caller, off the main thread. */
    override val installSource: InstallSource by lazy {
        DefaultInstallSource(appContext)
    }

    override val clock: Clock = Clock { System.currentTimeMillis() }
}
