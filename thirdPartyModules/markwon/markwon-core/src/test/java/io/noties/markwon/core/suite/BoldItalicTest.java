package io.noties.markwon.core.suite;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import io.noties.markwon.test.TestSpan;

import static io.noties.markwon.test.TestSpan.document;
import static io.noties.markwon.test.TestSpan.span;
import static io.noties.markwon.test.TestSpan.text;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class BoldItalicTest extends BaseSuiteTest {

  @Test
  public void GIVEN_bold_and_italic_delimiter_combinations_WHEN_rendering_Markdown_THEN_both_styles_cover_the_same_text() {

    final TestSpan.Document document = document(
      span(BOLD,
        span(ITALIC, text("bold italic"))));

    match("**_bold italic_**", document);
  }
}
