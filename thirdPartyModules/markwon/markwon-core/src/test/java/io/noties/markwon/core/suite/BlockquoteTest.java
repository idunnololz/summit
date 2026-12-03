package io.noties.markwon.core.suite;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import io.noties.markwon.test.TestSpan.Document;

import static io.noties.markwon.test.TestSpan.document;
import static io.noties.markwon.test.TestSpan.span;
import static io.noties.markwon.test.TestSpan.text;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class BlockquoteTest extends BaseSuiteTest {

  /*
    > First
    > > Second
    > > > Third
   */

  @Test
  public void GIVEN_nested_blockquotes_WHEN_rendering_Markdown_THEN_quote_spans_preserve_their_nesting() {

    final Document document = document(
      span(BLOCK_QUOTE,
        text("First\n\n"),
        span(BLOCK_QUOTE,
          text("Second\n\n"),
          span(BLOCK_QUOTE,
            text("Third"))))
    );

    matchInput("nested-blockquotes.md", document);
  }

  @Test
  public void GIVEN_a_single_blockquote_WHEN_rendering_Markdown_THEN_a_quote_span_covers_the_quoted_text() {

    final Document document = document(
      span(BLOCK_QUOTE, text("blockquote")));

    match("> blockquote", document);
  }
}
