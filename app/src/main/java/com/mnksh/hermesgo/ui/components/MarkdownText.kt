package com.mnksh.hermesgo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.commonmark.CommonMarkFlavourDescriptor
import org.intellij.markdown.parser.MarkdownParser

private val flavour = CommonMarkFlavourDescriptor()

private sealed interface MdBlock {
    data class Header(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class CodeBlock(val text: String) : MdBlock
    data class MdList(val items: List<String>, val ordered: Boolean) : MdBlock
    data class Quote(val text: String) : MdBlock
    data class Spacer(val height: Int = 4) : MdBlock
}

@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 14.sp,
    style: TextStyle = LocalTextStyle.current
) {
    val blocks = remember(text) { parseToBlocks(text) }
    val baseColor = if (color == Color.Unspecified) style.color else color
    val effectiveColor = if (baseColor == Color.Unspecified) MaterialTheme.colorScheme.onSurface else baseColor

    Column(modifier = modifier.fillMaxWidth()) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Header -> HeaderBlock(
                    level = block.level,
                    text = block.text,
                    baseFontSize = fontSize,
                    color = effectiveColor,
                    style = style
                )
                is MdBlock.Paragraph -> ParagraphBlock(
                    text = block.text,
                    fontSize = fontSize,
                    color = effectiveColor,
                    style = style
                )
                is MdBlock.CodeBlock -> CodeBlockView(text = block.text, color = effectiveColor)
                is MdBlock.MdList -> ListBlock(items = block.items, ordered = block.ordered, fontSize = fontSize, color = effectiveColor, style = style)
                is MdBlock.Quote -> QuoteBlock(text = block.text, fontSize = fontSize, color = effectiveColor, style = style)
                is MdBlock.Spacer -> Spacer(Modifier.height(block.height.dp))
            }
        }
    }
}

@Composable
private fun HeaderBlock(
    level: Int,
    text: String,
    baseFontSize: TextUnit,
    color: Color,
    style: TextStyle
) {
    val sizeMultiplier = when (level) {
        1 -> 1.5f
        2 -> 1.3f
        3 -> 1.18f
        4 -> 1.1f
        5 -> 1.05f
        else -> 1.0f
    }
    val headerSize = (baseFontSize.value * sizeMultiplier).coerceAtLeast(1f).sp
    val noPadding = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
    val headerStyle = style.copy(
        fontSize = headerSize,
        fontWeight = FontWeight.Bold,
        color = color,
        platformStyle = noPadding,
        lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
            alignment = androidx.compose.ui.text.style.LineHeightStyle.Alignment.Top,
            trim = androidx.compose.ui.text.style.LineHeightStyle.Trim.Both
        )
    )
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 2.dp),
        style = headerStyle
    )
}

@Composable
private fun ParagraphBlock(
    text: String,
    fontSize: TextUnit,
    color: Color,
    style: TextStyle
) {
    if (text.isBlank()) return
    val inline = renderInline(text, style, color, fontSize)
    val noPadding = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
    Text(
        text = inline,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        style = style.copy(
            fontSize = fontSize,
            color = color,
            platformStyle = noPadding,
            lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
                alignment = androidx.compose.ui.text.style.LineHeightStyle.Alignment.Top,
                trim = androidx.compose.ui.text.style.LineHeightStyle.Trim.Both
            )
        )
    )
}

@Composable
private fun ListBlock(
    items: List<String>,
    ordered: Boolean,
    fontSize: TextUnit,
    color: Color,
    style: TextStyle
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (ordered) "${index + 1}." else "•",
                    style = style.copy(fontSize = fontSize, color = color),
                    modifier = Modifier.width(24.dp)
                )
                Text(
                    text = renderInline(item, style, color, fontSize),
                    style = style.copy(fontSize = fontSize, color = color),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun CodeBlockView(text: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x22888888))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                color = color
            )
        )
    }
}

@Composable
private fun QuoteBlock(text: String, fontSize: TextUnit, color: Color, style: TextStyle) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp)
            .background(
                color.copy(alpha = 0.1f),
                RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = "│ $text",
            style = style.copy(
                fontSize = fontSize,
                color = color.copy(alpha = 0.8f),
                fontStyle = FontStyle.Italic
            )
        )
    }
}

private fun renderInline(
    text: String,
    baseStyle: TextStyle,
    baseColor: Color,
    baseFontSize: TextUnit
): AnnotatedString {
    return try {
        val tree = MarkdownParser(flavour).buildMarkdownTreeFromString(text)
        buildAnnotatedString {
            appendInlineChildren(tree, text, baseStyle, baseColor, baseFontSize)
        }
    } catch (e: Exception) {
        AnnotatedString(text)
    }
}

private fun AnnotatedString.Builder.appendInlineChildren(
    node: ASTNode,
    source: String,
    baseStyle: TextStyle,
    baseColor: Color,
    baseFontSize: TextUnit,
    baseSpan: SpanStyle = SpanStyle(color = baseColor, fontSize = baseFontSize)
) {
    for (child in node.children) {
        appendInlineNode(child, source, baseStyle, baseColor, baseFontSize, baseSpan)
    }
}

private fun AnnotatedString.Builder.appendInlineNode(
    node: ASTNode,
    source: String,
    baseStyle: TextStyle,
    baseColor: Color,
    baseFontSize: TextUnit,
    baseSpan: SpanStyle
) {
    when (node.type) {
        MarkdownTokenTypes.TEXT -> append(node.chars(source))
        MarkdownTokenTypes.WHITE_SPACE -> {
            if (length > 0 && lastOrEmpty() != ' ') append(" ")
        }
        MarkdownTokenTypes.HARD_LINE_BREAK,
        MarkdownTokenTypes.EOL -> {
            if (length > 0 && lastOrEmpty() != '\n') append("\n")
        }
        MarkdownTokenTypes.COLON,
        MarkdownTokenTypes.SINGLE_QUOTE,
        MarkdownTokenTypes.DOUBLE_QUOTE,
        MarkdownTokenTypes.EXCLAMATION_MARK -> { /* skip */ }
        MarkdownElementTypes.STRONG -> {
            val boldSpan = baseSpan.copy(fontWeight = FontWeight.Bold)
            pushStyle(boldSpan)
            appendInlineChildren(node, source, baseStyle, baseColor, baseFontSize, boldSpan)
            pop()
        }
        MarkdownElementTypes.EMPH -> {
            val italicSpan = baseSpan.copy(fontStyle = FontStyle.Italic)
            pushStyle(italicSpan)
            appendInlineChildren(node, source, baseStyle, baseColor, baseFontSize, italicSpan)
            pop()
        }
        MarkdownElementTypes.INLINE_LINK -> {
            val linkText = node.findChildOfType(MarkdownElementTypes.LINK_TEXT)
                ?.let { extractText(it, source) } ?: ""
            val linkSpan = baseSpan.copy(
                color = Color(0xFF1E88E5),
                textDecoration = TextDecoration.Underline
            )
            pushStyle(linkSpan)
            append(linkText)
            pop()
        }
        MarkdownElementTypes.CODE_SPAN -> {
            val codeSpan = baseSpan.copy(
                fontFamily = FontFamily.Monospace,
                background = Color(0x33888888)
            )
            pushStyle(codeSpan)
            append(node.chars(source))
            pop()
        }
        else -> {
            appendInlineChildren(node, source, baseStyle, baseColor, baseFontSize, baseSpan)
        }
    }
}

private fun parseToBlocks(markdown: String): List<MdBlock> {
    if (markdown.isBlank()) return emptyList()
    return try {
        val tree = MarkdownParser(flavour).buildMarkdownTreeFromString(markdown)
        val blocks = mutableListOf<MdBlock>()
        for (child in tree.children) {
            collectBlocks(child, markdown, blocks)
        }
        blocks
    } catch (e: Exception) {
        listOf(MdBlock.Paragraph(markdown))
    }
}

private fun collectBlocks(node: ASTNode, source: String, blocks: MutableList<MdBlock>) {
    when (node.type) {
        MarkdownElementTypes.ATX_1,
        MarkdownElementTypes.ATX_2,
        MarkdownElementTypes.ATX_3,
        MarkdownElementTypes.ATX_4,
        MarkdownElementTypes.ATX_5,
        MarkdownElementTypes.ATX_6 -> {
            val level = node.type.toString().removePrefix("ATX_").toIntOrNull() ?: 1
            val text = extractHeaderText(node, source)
            if (text.isNotBlank()) {
                blocks.add(MdBlock.Header(level, text))
                blocks.add(MdBlock.Spacer(2))
            }
        }
        MarkdownElementTypes.PARAGRAPH -> {
            val text = extractText(node, source)
            if (text.isNotBlank()) {
                blocks.add(MdBlock.Paragraph(text))
                blocks.add(MdBlock.Spacer(4))
            }
        }
        MarkdownElementTypes.CODE_FENCE,
        MarkdownElementTypes.CODE_BLOCK -> {
            val text = extractCodeBlockText(node, source)
            if (text.isNotBlank()) {
                blocks.add(MdBlock.CodeBlock(text))
                blocks.add(MdBlock.Spacer(4))
            }
        }
        MarkdownElementTypes.UNORDERED_LIST -> {
            val items = node.children
                .filter { it.type == MarkdownElementTypes.LIST_ITEM }
                .map { extractListItemText(it, source) }
            if (items.isNotEmpty()) {
                blocks.add(MdBlock.MdList(items, ordered = false))
                blocks.add(MdBlock.Spacer(4))
            }
        }
        MarkdownElementTypes.ORDERED_LIST -> {
            val items = node.children
                .filter { it.type == MarkdownElementTypes.LIST_ITEM }
                .map { extractListItemText(it, source) }
            if (items.isNotEmpty()) {
                blocks.add(MdBlock.MdList(items, ordered = true))
                blocks.add(MdBlock.Spacer(4))
            }
        }
        MarkdownElementTypes.BLOCK_QUOTE -> {
            val text = extractText(node, source)
            if (text.isNotBlank()) {
                blocks.add(MdBlock.Quote(text))
                blocks.add(MdBlock.Spacer(4))
            }
        }
        else -> {
            for (child in node.children) {
                collectBlocks(child, source, blocks)
            }
        }
    }
}

private fun extractHeaderText(node: ASTNode, source: String): String {
    val sb = StringBuilder()
    var firstText = true
    for (child in node.children) {
        when (child.type) {
            MarkdownTokenTypes.TEXT -> {
                var t = child.chars(source)
                if (firstText) {
                    t = t.trimStart().trimStart('#').trimStart()
                    firstText = false
                }
                if (t.isNotEmpty()) sb.append(t)
            }
            MarkdownTokenTypes.WHITE_SPACE -> {
                if (sb.isNotEmpty() && sb.last() != ' ') sb.append(' ')
            }
        }
    }
    return sb.toString().trim().trimEnd('#').trim()
}

private fun extractListItemText(node: ASTNode, source: String): String {
    return extractText(node, source)
}

private fun extractCodeBlockText(node: ASTNode, source: String): String {
    val sb = StringBuilder()
    for (child in node.children) {
        val t = child.chars(source)
        when (child.type) {
            MarkdownTokenTypes.EOL -> sb.append('\n')
            MarkdownTokenTypes.WHITE_SPACE -> sb.append(' ')
            else -> sb.append(t)
        }
    }
    return sb.toString().trim()
}

private fun extractText(node: ASTNode, source: String): String {
    val sb = StringBuilder()
    for (child in node.children) {
        when (child.type) {
            MarkdownTokenTypes.TEXT -> sb.append(child.chars(source))
            MarkdownTokenTypes.WHITE_SPACE -> {
                if (sb.isNotEmpty() && sb.last() != ' ' && sb.last() != '\n') sb.append(' ')
            }
            MarkdownTokenTypes.EOL,
            MarkdownTokenTypes.HARD_LINE_BREAK -> {
                if (sb.isNotEmpty() && sb.last() != '\n') sb.append('\n')
            }
            MarkdownElementTypes.PARAGRAPH,
            MarkdownElementTypes.EMPH,
            MarkdownElementTypes.STRONG,
            MarkdownElementTypes.CODE_SPAN -> {
                sb.append(extractText(child, source))
            }
            else -> {}
        }
    }
    return sb.toString().trim()
}

private fun ASTNode.findChildOfType(type: org.intellij.markdown.IElementType): ASTNode? {
    return children.firstOrNull { it.type == type }
}

private fun ASTNode.chars(source: String): String {
    return source.substring(startOffset, endOffset)
}

private fun AnnotatedString.Builder.lastOrEmpty(): Char {
    if (length == 0) return ' '
    val s = toString()
    return s[s.length - 1]
}
