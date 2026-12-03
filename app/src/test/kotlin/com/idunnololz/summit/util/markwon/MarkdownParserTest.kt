package com.idunnololz.summit.util.markwon

import com.google.common.truth.Truth.assertThat
import org.commonmark.node.Emphasis
import org.commonmark.node.HardLineBreak
import org.commonmark.node.Image
import org.commonmark.node.Link
import org.commonmark.node.Node
import org.commonmark.node.Paragraph
import org.commonmark.node.SoftLineBreak
import org.commonmark.node.StrongEmphasis
import org.commonmark.node.Text
import org.commonmark.parser.Parser
import org.junit.Test

class MarkdownParserTest {

  private val parser = Parser.builder()
    .apply(InlineHtmlFixerPlugin::configureParser)
    .customBlockParserFactory(SpoilerBlockParser.SpoilerBlockParserFactory())
    .build()

  @Test
  fun `GIVEN link and image references WHEN parsing Markdown THEN reference metadata and label formatting survive`() {
    val document = parser.parse(
      "[*label*][Site] ![preview][site]\n\n[site]: https://example.org/ \"Title\"",
    )
    val (linkNode, space, imageNode) = document.firstChild.children().toList()
    val link = linkNode as Link
    val image = imageNode as Image

    assertThat(link.destination).isEqualTo("https://example.org/")
    assertThat(link.title).isEqualTo("Title")
    assertThat(link.firstChild).isInstanceOf(Emphasis::class.java)
    assertThat((link.firstChild.firstChild as Text).literal).isEqualTo("label")
    assertThat((space as Text).literal).isEqualTo(" ")
    assertThat(image.destination).isEqualTo(link.destination)
    assertThat(image.title).isEqualTo("Title")
    assertThat((image.firstChild as Text).literal).isEqualTo("preview")
    assertThat(image.next).isNull()
  }

  @Test
  fun `GIVEN a multiline reference and a titled inline link WHEN parsing Markdown THEN both destinations resolve`() {
    val document = parser.parse(
      "[ref][Two\nWords] [inline](<a b> \"quoted\\\" title\")\n\n[two words]: /ref",
    )
    val (reference, _, inline) = document.firstChild.children().toList()

    assertThat((reference as Link).destination).isEqualTo("/ref")
    assertThat((inline as Link).destination).isEqualTo("a b")
    assertThat(inline.title).isEqualTo("quoted\" title")
    assertThat(inline.next).isNull()
  }

  @Test
  fun `GIVEN nested emphasis and an extra delimiter WHEN parsing Markdown THEN only paired delimiters are consumed`() {
    val document = parser.parse("***one &amp; two*** and **three*")
    val (nested, separator, single) = document.firstChild.children().toList()

    assertThat(nested).isInstanceOf(Emphasis::class.java)
    assertThat(nested.firstChild).isInstanceOf(StrongEmphasis::class.java)
    assertThat((nested.firstChild.firstChild as Text).literal).isEqualTo("one & two")
    assertThat(nested.firstChild.firstChild.next).isNull()
    assertThat((separator as Text).literal).isEqualTo(" and *")
    assertThat(single).isInstanceOf(Emphasis::class.java)
    assertThat((single.firstChild as Text).literal).isEqualTo("three")
  }

  @Test
  fun `GIVEN HTML an autolink and line breaks WHEN parsing Markdown THEN only the HTML stays literal`() {
    val document = parser.parse("a <b>html</b>\nb  \n<me@example.org>")
    val (html, softBreak, text, hardBreak, autolinkNode) = document.firstChild.children().toList()
    val autolink = autolinkNode as Link

    assertThat((html as Text).literal).isEqualTo("a <b>html</b>")
    assertThat(softBreak).isInstanceOf(SoftLineBreak::class.java)
    assertThat((text as Text).literal).isEqualTo("b")
    assertThat(hardBreak).isInstanceOf(HardLineBreak::class.java)
    assertThat(autolink.destination).isEqualTo("mailto:me@example.org")
    assertThat((autolink.firstChild as Text).literal).isEqualTo("me@example.org")
    assertThat(autolink.next).isNull()
  }

  @Test
  fun `GIVEN emphasis inside literal HTML WHEN parsing Markdown THEN the emphasis is parsed`() {
    val document = parser.parse("a <span title=\"*word*\">b</span>")
    val (opening, emphasis, closing) = document.firstChild.children().toList()

    assertThat((opening as Text).literal).isEqualTo("a <span title=\"")
    assertThat(emphasis).isInstanceOf(Emphasis::class.java)
    assertThat((emphasis.firstChild as Text).literal).isEqualTo("word")
    assertThat((closing as Text).literal).isEqualTo("\">b</span>")
    assertThat(closing.next).isNull()
  }

  @Test
  fun `GIVEN a spoiler with emphasis in its title WHEN parsing Markdown THEN the title and block boundary are kept`() {
    val document = parser.parse("::: spoiler *Title*\nHidden\n\n:::\n\nOutside")
    val spoiler = document.firstChild as SpoilerBlock

    assertThat(spoiler.title).isEqualTo("*Title*")
    val emphasis = spoiler.titleNode?.firstChild as Emphasis
    assertThat((emphasis.firstChild as Text).literal).isEqualTo("Title")
    assertThat(spoiler.firstChild).isInstanceOf(Paragraph::class.java)
    assertThat((spoiler.firstChild.firstChild as Text).literal).isEqualTo("Hidden")
    assertThat(spoiler.next).isInstanceOf(Paragraph::class.java)
    assertThat((spoiler.next.firstChild as Text).literal).isEqualTo("Outside")
  }

  private fun Node.children(): Sequence<Node> = generateSequence(firstChild) { it.next }
}
