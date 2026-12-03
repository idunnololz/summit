package io.noties.markwon.core.suite;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import io.noties.markwon.test.TestSpan.Document;

import static io.noties.markwon.test.TestSpan.args;
import static io.noties.markwon.test.TestSpan.document;
import static io.noties.markwon.test.TestSpan.span;
import static io.noties.markwon.test.TestSpan.text;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class FirstTest extends BaseSuiteTest {

  /*
  Here is some [link](https://my.href)
  **bold _bold italic_ bold** normal
   */

  @Test
  public void GIVEN_a_link_and_nested_emphasis_WHEN_rendering_Markdown_THEN_the_link_bold_and_italic_spans_are_retained() {

    final Document document = document(
      text("Here is some "),
      span(LINK,
        args("href", "https://my.href"),
        text("link")),
      text(" "),
      span(BOLD,
        text("bold "),
        span(ITALIC,
          text("bold italic")),
        text(" bold")),
      text(" normal")
    );

    matchInput("first.md", document);
  }
}
