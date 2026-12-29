// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import io.github.sudiptokumar.readme.R
import io.github.sudiptokumar.readme.domain.model.CodeFiles
import io.github.sudiptokumar.readme.domain.model.CodePreview
import io.github.sudiptokumar.readme.domain.model.CsvParser
import io.github.sudiptokumar.readme.domain.model.SearchMatches
import io.github.sudiptokumar.readme.rendering.CodeHighlighting
import io.github.sudiptokumar.readme.rendering.CodeRun
import io.github.sudiptokumar.readme.ui.theme.mdColors
import java.io.ByteArrayInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The code-file reader: full colour syntax from the same Prism4j / TextMate engines that colour
 * fenced blocks, line numbers, wrap toggle, copy-all, font size, and the app search highlighted
 * in place (the toolbar search drives it). Very large files are preview-capped with a notice;
 * search and copy-all still cover the whole document. HTML files also get an offline in-app
 * preview and an open-in-browser action. Viewing only: nothing here writes the file.
 */
@Composable
fun CodeFileViewer(
    content: String,
    displayName: String,
    documentUri: Uri?,
    highlighting: CodeHighlighting,
    documentKey: Any = documentUri?.toString() ?: displayName,
    fontScale: Float = 1f,
    wrapDefault: Boolean = false,
    searchMatches: SearchMatches = SearchMatches.EMPTY,
    currentMatchIndex: Int = 0,
    modifier: Modifier = Modifier,
) {
    val isHtml = CodeFiles.isHtml(displayName)
    // Keyed by document identity, not display name: two index.html files in different
    // folders must not share state, and JavaScript defaults off for every file opened
    // (remember, not rememberSaveable, so it never survives into a new open).
    var showPreview by remember(documentKey) { mutableStateOf(false) }
    var javaScript by remember(documentKey) { mutableStateOf(false) }
    val context = LocalContext.current
    val noBrowser = stringResource(R.string.code_no_browser)

    Column(modifier = modifier.fillMaxSize().background(mdColors().codeBlockBg)) {
        if (isHtml) {
            // v1.0.7 (Karn phone test): compact symmetrical bar. Tabs left with tight
            // padding, JS label + toggle pinned right and fully inside the screen;
            // the old long "JavaScript on or off" label wrapped and pushed the
            // toggle off the right edge at phone width.
            Row(
                modifier = Modifier.fillMaxWidth().background(mdColors().secondarySurface)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HtmlTab(
                    text = CodeFiles.labelOf(displayName),
                    selected = !showPreview,
                    onClick = { showPreview = false },
                )
                HtmlTab(
                    text = stringResource(R.string.code_preview),
                    selected = showPreview,
                    onClick = { showPreview = true },
                )
                HtmlTab(
                    text = stringResource(R.string.code_browser),
                    selected = false,
                    onClick = {
                        if (!openHtmlInBrowser(context, documentUri, content, displayName)) {
                            Toast.makeText(context, noBrowser, Toast.LENGTH_LONG).show()
                        }
                    },
                )
                Box(modifier = Modifier.weight(1f))
                if (showPreview) {
                    Text(
                        text = stringResource(R.string.code_javascript),
                        color = if (javaScript) mdColors().accent else mdColors().secondaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    Switch(checked = javaScript, onCheckedChange = { javaScript = it })
                }
            }
        }
        if (isHtml && showPreview) {
            Text(
                text = stringResource(R.string.code_html_note),
                color = mdColors().secondaryText,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().background(mdColors().secondarySurface)
                    .padding(horizontal = 12.dp, vertical = 2.dp),
            )
            HtmlPreview(
                content = content,
                documentUri = documentUri,
                javaScriptEnabled = javaScript,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        } else {
            CodeLines(
                content = content,
                displayName = displayName,
                highlighting = highlighting,
                fontScale = fontScale,
                wrapDefault = wrapDefault,
                searchMatches = searchMatches,
                currentMatchIndex = currentMatchIndex,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}

/** One compact tab in the HTML bar: accent + bold when selected, tight padding. */
@Composable
private fun HtmlTab(text: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            color = if (selected) mdColors().accent else mdColors().secondaryText,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
        )
    }
}

/** CSV/TSV reader: a table with a sticky header row, plus the raw coloured source. */
@Composable
fun CsvFileViewer(
    content: String,
    displayName: String,
    highlighting: CodeHighlighting,
    fontScale: Float = 1f,
    wrapDefault: Boolean = false,
    searchMatches: SearchMatches = SearchMatches.EMPTY,
    currentMatchIndex: Int = 0,
    modifier: Modifier = Modifier,
) {
    var showTable by rememberSaveable(displayName) { mutableStateOf(true) }
    var fontFactor by rememberSaveable(displayName) { mutableFloatStateOf(1f) }
    val context = LocalContext.current
    // Parsing runs off the main thread: a multi-megabyte CSV must not stall the UI.
    val table by produceState<io.github.sudiptokumar.readme.domain.model.CsvTable?>(
        initialValue = null,
        content,
        displayName,
    ) {
        value = null
        value = withContext(Dispatchers.Default) {
            CsvParser.parse(content, CodeFiles.delimiterOf(displayName))
        }
    }

    Column(modifier = modifier.fillMaxSize().background(mdColors().primaryBackground)) {
        ViewerBar(
            label = CodeFiles.labelOf(displayName),
            onCopyAll = { copyAll(context, displayName, content) },
            onSmaller = { fontFactor = (fontFactor - 0.1f).coerceAtLeast(0.7f) },
            onLarger = { fontFactor = (fontFactor + 0.1f).coerceAtMost(1.8f) },
        ) {
            TextButton(onClick = { showTable = true }) {
                Text(
                    text = stringResource(R.string.code_table),
                    color = if (showTable) mdColors().accent else mdColors().secondaryText,
                    fontWeight = FontWeight.Bold,
                )
            }
            TextButton(onClick = { showTable = false }) {
                Text(
                    text = stringResource(R.string.code_raw),
                    color = if (showTable) mdColors().secondaryText else mdColors().accent,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        if (showTable) {
            val parsed = table
            if (parsed == null) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else {
                if (parsed.truncated) {
                    Notice(stringResource(R.string.code_table_large_notice, parsed.rows.size))
                }
                CsvTableView(parsed.rows, fontScale * fontFactor, Modifier.weight(1f).fillMaxWidth())
            }
        } else {
            CodeLines(
                content = content,
                displayName = displayName,
                highlighting = highlighting,
                fontScale = fontScale,
                wrapDefault = wrapDefault,
                searchMatches = searchMatches,
                currentMatchIndex = currentMatchIndex,
                showBar = false,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ViewerBar(
    label: String,
    onCopyAll: () -> Unit,
    onSmaller: () -> Unit,
    onLarger: () -> Unit,
    extra: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth().background(mdColors().secondarySurface)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = mdColors().accent,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.padding(end = 4.dp),
        )
        extra()
        Box(modifier = Modifier.weight(1f))
        IconButton(onClick = onSmaller) {
            Icon(
                imageVector = Icons.Filled.TextDecrease,
                contentDescription = stringResource(R.string.settings_smaller_text),
                tint = mdColors().primaryText,
            )
        }
        IconButton(onClick = onLarger) {
            Icon(
                imageVector = Icons.Filled.TextIncrease,
                contentDescription = stringResource(R.string.settings_larger_text),
                tint = mdColors().primaryText,
            )
        }
        TextButton(onClick = onCopyAll) {
            Text(text = stringResource(R.string.code_copy_all), color = mdColors().primaryText)
        }
    }
}

@Composable
private fun Notice(text: String) {
    Text(
        text = text,
        color = mdColors().secondaryText,
        fontSize = 12.sp,
        modifier = Modifier.fillMaxWidth().background(mdColors().secondarySurface)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun CodeLines(
    content: String,
    displayName: String,
    highlighting: CodeHighlighting,
    fontScale: Float,
    wrapDefault: Boolean,
    searchMatches: SearchMatches,
    currentMatchIndex: Int,
    modifier: Modifier = Modifier,
    showBar: Boolean = true,
) {
    val context = LocalContext.current
    val preview = remember(content) { CodePreview.cap(content) }
    val language = remember(displayName) { CodeFiles.languageOf(displayName) }
    var wrap by rememberSaveable(displayName) { mutableStateOf(wrapDefault) }
    var fontFactor by rememberSaveable(displayName) { mutableFloatStateOf(1f) }
    val fontSize = (13f * fontScale * fontFactor).coerceIn(9f, 28f)

    var runs by remember(preview.text, language) { mutableStateOf<List<CodeRun>>(emptyList()) }
    LaunchedEffect(preview.text, language) {
        val engine = language?.let { highlighting.engineFor(it, coloursAtBind = false) }
        if (engine != null) {
            val toColour = preview.text.take(CodePreview.MAX_HIGHLIGHT_CHARS)
            runs = engine.first.tokenizeAsync(engine.second, toColour).orEmpty()
        }
    }

    val lines = remember(preview.text) { preview.text.split("\n") }
    val lineStarts = remember(lines) {
        IntArray(lines.size).also { starts ->
            var at = 0
            lines.forEachIndexed { i, line -> starts[i] = at; at += line.length + 1 }
        }
    }
    val runsByLine = remember(runs, lines.size) { groupByLine(runs, lineStarts) }
    val searchByLine = remember(searchMatches, currentMatchIndex, lines.size) {
        val byLine = HashMap<Int, MutableList<Triple<Int, Int, Boolean>>>()
        searchMatches.forEachIndexed { index, match ->
            val line = lineOf(lineStarts, match.startIndex)
            if (line in lines.indices) {
                byLine.getOrPut(line) { ArrayList() }
                    .add(Triple(match.startIndex, match.startIndex + match.content.length, index == currentMatchIndex))
            }
        }
        byLine
    }

    val listState = rememberLazyListState()
    LaunchedEffect(searchMatches, currentMatchIndex) {
        val match = searchMatches.getOrNull(currentMatchIndex) ?: return@LaunchedEffect
        val line = lineOf(lineStarts, match.startIndex)
        if (line in lines.indices) listState.animateScrollToItem(line)
    }

    val colors = mdColors()
    val gutterWidth = ((lines.size.toString().length * fontSize * 0.62f) + 16f).dp
    val maxLineChars = remember(lines) { lines.maxOfOrNull { it.length } ?: 0 }
    val contentWidth = (gutterWidth.value + maxLineChars * fontSize * 0.62f + 24f)
        .coerceIn(320f, 8000f).dp

    Column(modifier = modifier.background(colors.codeBlockBg)) {
        if (showBar) {
            ViewerBar(
                label = CodeFiles.labelOf(displayName),
                onCopyAll = { copyAll(context, displayName, content) },
                onSmaller = { fontFactor = (fontFactor - 0.1f).coerceAtLeast(0.7f) },
                onLarger = { fontFactor = (fontFactor + 0.1f).coerceAtMost(1.8f) },
            ) {
                TextButton(onClick = { wrap = !wrap }) {
                    Text(
                        text = stringResource(R.string.code_wrap),
                        color = if (wrap) colors.accent else colors.secondaryText,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        if (preview.truncated) {
            Notice(stringResource(R.string.code_large_notice, preview.shownLines))
        }
        val list: @Composable (Modifier) -> Unit = { listModifier ->
            LazyColumn(state = listState, modifier = listModifier) {
                itemsIndexed(lines) { index, line ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = (index + 1).toString(),
                            color = colors.lineNumbers,
                            fontFamily = FontFamily.Monospace,
                            fontSize = fontSize.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(gutterWidth)
                                .background(colors.gutterBg)
                                .padding(end = 8.dp),
                        )
                        Text(
                            text = colouredLine(
                                line = line.removeSuffix("\r"),
                                lineStart = lineStarts[index],
                                runs = runsByLine[index].orEmpty(),
                                search = searchByLine[index].orEmpty(),
                                syntax = colors.codeSyntax,
                                base = colors.editorText,
                                searchBg = colors.searchHighlight,
                                searchFocusedBg = colors.searchHighlightFocused,
                            ),
                            color = colors.editorText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = fontSize.sp,
                            softWrap = wrap,
                            modifier = Modifier.padding(start = 8.dp, end = 12.dp),
                        )
                    }
                }
            }
        }
        if (wrap) {
            list(Modifier.fillMaxSize())
        } else {
            Box(modifier = Modifier.fillMaxSize().horizontalScroll(rememberScrollState())) {
                list(Modifier.width(contentWidth).fillMaxSize())
            }
        }
    }
}

@Composable
private fun CsvTableView(rows: List<List<String>>, fontScale: Float, modifier: Modifier = Modifier) {
    val colors = mdColors()
    val fontSize = (13f * fontScale).coerceIn(9f, 26f)
    val columnCount = rows.maxOfOrNull { it.size } ?: 0
    val widths = remember(rows, fontSize) {
        (0 until columnCount).map { col ->
            val longest = rows.maxOfOrNull { it.getOrNull(col)?.length ?: 0 } ?: 0
            (longest.coerceIn(6, 28) * fontSize * 0.62f + 24f).dp
        }
    }
    // A column reads as numbers when most body cells parse as numbers; those
    // cells right-align so digits line up (Reader-style table, v1.0.7).
    val numericColumns = remember(rows, columnCount) {
        (0 until columnCount).map { col ->
            val body = rows.drop(1).mapNotNull { it.getOrNull(col)?.trim() }.filter { it.isNotEmpty() }
            body.isNotEmpty() && body.count { it.replace(",", "").toDoubleOrNull() != null } * 2 >= body.size
        }
    }
    val tableWidth = widths.fold(48.dp) { acc, w -> acc + w }
    Box(
        modifier = modifier
            .background(colors.primaryBackground)
            .horizontalScroll(rememberScrollState())
            .padding(12.dp),
    ) {
        Column(
            modifier = Modifier.width(tableWidth).fillMaxSize()
                .background(colors.primaryBackground)
                .border(1.dp, colors.border),
        ) {
            // Header row stays put while the body scrolls under it.
            rows.firstOrNull()?.let { header ->
                CsvRow(header, widths, fontSize, header = true, rowNumber = null, numericColumns, zebra = false)
            }
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                itemsIndexed(rows.drop(1)) { index, row ->
                    CsvRow(
                        row, widths, fontSize,
                        header = false, rowNumber = index + 2,
                        numericColumns = numericColumns, zebra = index % 2 == 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun CsvRow(
    cells: List<String>,
    widths: List<androidx.compose.ui.unit.Dp>,
    fontSize: Float,
    header: Boolean,
    rowNumber: Int?,
    numericColumns: List<Boolean> = emptyList(),
    zebra: Boolean = false,
) {
    val colors = mdColors()
    // Reader feeling in read.me brand: coral-tinted header, light grid lines,
    // subtle zebra rows, comfortable cell padding.
    val rowBackground = when {
        header -> colors.accent.copy(alpha = 0.18f)
        zebra -> colors.secondarySurface.copy(alpha = 0.55f)
        else -> colors.primaryBackground
    }
    Row(
        modifier = Modifier.fillMaxWidth().background(rowBackground)
            .border(width = 0.5.dp, color = colors.border.copy(alpha = 0.7f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rowNumber?.toString().orEmpty(),
            color = colors.lineNumbers,
            fontFamily = FontFamily.Monospace,
            fontSize = (fontSize - 1f).coerceAtLeast(9f).sp,
            textAlign = TextAlign.End,
            modifier = Modifier.width(48.dp)
                .border(width = 0.5.dp, color = colors.border.copy(alpha = 0.7f))
                .padding(horizontal = 8.dp, vertical = 9.dp),
        )
        widths.forEachIndexed { col, width ->
            val numeric = !header && numericColumns.getOrElse(col) { false }
            Text(
                text = cells.getOrNull(col).orEmpty(),
                color = if (header) colors.primaryText else colors.editorText,
                fontWeight = if (header) FontWeight.Bold else FontWeight.Normal,
                fontFamily = if (header) FontFamily.Default else FontFamily.Monospace,
                fontSize = fontSize.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (numeric) TextAlign.End else TextAlign.Start,
                modifier = Modifier.width(width)
                    .border(width = 0.5.dp, color = colors.border.copy(alpha = 0.7f))
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            )
        }
    }
}

/** One line with syntax colours and search highlights applied, in source order. */
private fun colouredLine(
    line: String,
    lineStart: Int,
    runs: List<CodeRun>,
    search: List<Triple<Int, Int, Boolean>>,
    syntax: io.github.sudiptokumar.readme.ui.theme.CodeSyntaxColors,
    base: Color,
    searchBg: Color,
    searchFocusedBg: Color,
): AnnotatedString = buildAnnotatedString {
    append(line.ifEmpty { " " })
    runs.forEach { run ->
        val start = (run.start - lineStart).coerceIn(0, line.length)
        val end = (run.end - lineStart).coerceIn(0, line.length)
        val color = run.role.colorIn(syntax)
        if (end > start && color != null) addStyle(SpanStyle(color = color), start, end)
        val bg = run.role.lineBackgroundIn(syntax)
        if (end > start && bg != null) addStyle(SpanStyle(background = bg), start, end)
    }
    search.forEach { (from, to, focused) ->
        val start = (from - lineStart).coerceIn(0, line.length)
        val end = (to - lineStart).coerceIn(0, line.length)
        if (end > start) {
            addStyle(
                SpanStyle(color = base, background = if (focused) searchFocusedBg else searchBg),
                start,
                end,
            )
        }
    }
}

private fun lineOf(lineStarts: IntArray, offset: Int): Int {
    var lo = 0
    var hi = lineStarts.lastIndex
    var answer = 0
    while (lo <= hi) {
        val mid = (lo + hi) / 2
        if (lineStarts[mid] <= offset) {
            answer = mid
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }
    return answer
}

private fun groupByLine(runs: List<CodeRun>, lineStarts: IntArray): Map<Int, List<CodeRun>> {
    if (runs.isEmpty() || lineStarts.isEmpty()) return emptyMap()
    val byLine = HashMap<Int, MutableList<CodeRun>>()
    runs.forEach { run ->
        val first = lineOf(lineStarts, run.start)
        val last = lineOf(lineStarts, maxOf(run.start, run.end - 1))
        for (line in first..minOf(last, first + 999)) {
            byLine.getOrPut(line) { ArrayList() }.add(run)
        }
    }
    return byLine
}

@Suppress("TooGenericExceptionCaught")
private fun copyAll(context: Context, label: String, content: String) {
    val copied = try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, content))
        true
    } catch (e: Exception) {
        false
    }
    Toast.makeText(
        context,
        if (copied) R.string.render_code_copied else R.string.render_code_too_large_to_copy,
        Toast.LENGTH_SHORT,
    ).show()
}

/**
 * Offline HTML preview. Remote loads are refused (the app has no internet permission anyway),
 * JavaScript is off until the user turns it on for this document, and only linked files in
 * the document's own folder (or below it) on the same scheme and authority are served, and
 * only when Android lets this app read them; anything else quietly 404s. Navigation to the
 * web, and to files outside that folder, is blocked.
 */
@Composable
private fun HtmlPreview(
    content: String,
    documentUri: Uri?,
    javaScriptEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val webView = remember { WebView(context) }
    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }
    LaunchedEffect(content, documentUri, javaScriptEnabled) {
        webView.settings.apply {
            @Suppress("SetJavaScriptEnabled")
            this.javaScriptEnabled = javaScriptEnabled
            domStorageEnabled = false
            allowFileAccess = true
            allowContentAccess = true
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            builtInZoomControls = true
            displayZoomControls = false
            safeBrowsingEnabled = true
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url
                return when (url.scheme?.lowercase()) {
                    "data", "about", "blob" -> false
                    "file", "content" -> !isSiblingResource(documentUri, url)
                    else -> true
                }
            }

            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest,
            ): WebResourceResponse? {
                val url = request.url
                return when (url.scheme?.lowercase()) {
                    "http", "https", "ws", "wss", "ftp" ->
                        WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
                    // file: and content: subresources go through the sibling check too, so a
                    // page cannot reach outside its own folder by absolute URI.
                    "content", "file" -> siblingResponse(context, documentUri, url)
                    else -> null // data:, blob: load as the WebView normally would
                }
            }
        }
        webView.loadDataWithBaseURL(documentUri?.toString(), content, "text/html", "UTF-8", null)
    }
    AndroidView(factory = { webView }, modifier = modifier)
}

/**
 * True only when [url] sits in [documentUri]'s own folder or below it, on the same scheme
 * and authority. A page must not be able to read arbitrary `content:`/`file:` URIs (other
 * apps' providers, other folders) just because this app holds some grant. `..` segments are
 * refused outright, and an unsaved document (no URI) has no siblings at all.
 */
internal fun isSiblingResource(documentUri: Uri?, url: Uri): Boolean {
    if (documentUri == null) return false
    if (!documentUri.scheme.equals(url.scheme, ignoreCase = true)) return false
    if (documentUri.authority != url.authority) return false
    val documentPath = documentUri.path ?: return false
    val path = url.path ?: return false
    if (path.split('/').any { it == ".." }) return false
    val folder = documentPath.substringBeforeLast('/', missingDelimiterValue = "")
    if (path == documentPath) return true
    // A document at the root has only root-level siblings, not the whole provider.
    return if (folder.isEmpty()) {
        !path.removePrefix("/").contains('/')
    } else {
        path.startsWith("$folder/")
    }
}

/** A linked file beside the document, or an empty 404 when it is not a sibling / not granted. */
@Suppress("TooGenericExceptionCaught")
private fun siblingResponse(context: Context, documentUri: Uri?, url: Uri): WebResourceResponse {
    val empty = { WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(ByteArray(0))) }
    if (!isSiblingResource(documentUri, url)) return empty()
    return try {
        val stream = context.contentResolver.openInputStream(url) ?: return empty()
        val ext = MimeTypeMap.getFileExtensionFromUrl(url.toString())
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
        WebResourceResponse(mime, "UTF-8", stream)
    } catch (e: Exception) {
        empty()
    }
}
