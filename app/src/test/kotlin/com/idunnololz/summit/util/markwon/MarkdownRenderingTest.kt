package com.idunnololz.summit.util.markwon

import android.app.Application
import android.text.Spanned
import android.text.style.StrikethroughSpan
import com.google.common.truth.Truth.assertThat
import io.noties.markwon.Markwon
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin
import io.noties.markwon.ext.tables.TablePlugin
import io.noties.markwon.ext.tables.TableRowSpan
import io.noties.markwon.simple.ext.SimpleExtPlugin
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34], application = Application::class)
class MarkdownRenderingTest {

  @Test
  fun `GIVEN scripts and strikethrough in a table WHEN rendering Markdown THEN cell spans cover the intended ranges`() {
    val context = RuntimeEnvironment.getApplication()
    val markwon = Markwon.builder(context)
      .usePlugin(TablePlugin.create(context))
      .usePlugin(StrikethroughPlugin.create())
      .usePlugin(InlineHtmlFixerPlugin)
      .usePlugin(SimpleExtPlugin.create().addExtension(1, '^') { _, _ -> SuperScriptSpan() })
      .usePlugin(SimpleExtPlugin.create().addExtension(1, '~') { _, _ -> SubScriptSpan() })
      .build()

    val markdown = markwon.toMarkdown("| Example |\n| --- |\n| H~2~O m^2^ ~~old~~ |")
    val rows = markdown.getSpans(0, markdown.length, TableRowSpan::class.java)
      .sortedBy(markdown::getSpanStart)
    assertThat(rows).hasSize(2)

    val body = rows.last().cells.single().text as Spanned
    assertThat(body.toString()).isEqualTo("H2O m2 old")
    assertSpan(body, SubScriptSpan::class.java, 1, 2)
    assertSpan(body, SuperScriptSpan::class.java, 5, 6)
    assertSpan(body, StrikethroughSpan::class.java, 7, 10)
  }

  private fun assertSpan(text: Spanned, type: Class<*>, start: Int, end: Int) {
    val span = text.getSpans(0, text.length, type).single()
    assertThat(text.getSpanStart(span)).isEqualTo(start)
    assertThat(text.getSpanEnd(span)).isEqualTo(end)
  }
}
