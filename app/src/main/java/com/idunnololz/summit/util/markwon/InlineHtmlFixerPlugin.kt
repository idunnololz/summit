package com.idunnololz.summit.util.markwon

import io.noties.markwon.AbstractMarkwonPlugin
import org.commonmark.internal.inline.AutolinkInlineParser
import org.commonmark.node.Text
import org.commonmark.parser.Parser
import org.commonmark.parser.beta.InlineContentParser
import org.commonmark.parser.beta.InlineContentParserFactory
import org.commonmark.parser.beta.ParsedInline

/**
 * Prevents Markwon from parsing things in angle brackets. Eg. `<some_text>` should not be parsed
 * and should stay as `<some_text>`. Meanwhile, `<g@g.com>` should be parsed.
 */
internal object InlineHtmlFixerPlugin : AbstractMarkwonPlugin() {

  override fun configureParser(builder: Parser.Builder) {
    builder.customInlineContentParserFactory(object : InlineContentParserFactory {
      override fun getTriggerCharacters(): Set<Char> = setOf('<')

      override fun create(): InlineContentParser {
        val autolinkParser = AutolinkInlineParser()
        return InlineContentParser { state ->
          val scanner = state.scanner()
          val start = scanner.position()
          autolinkParser.tryParse(state) ?: run {
            scanner.setPosition(start)
            scanner.next()
            ParsedInline.of(Text("<"), scanner.position())
          }
        }
      }
    })
  }
}
