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
public class EmphasisTest extends BaseSuiteTest {

  @Test
  public void GIVEN_asterisk_and_underscore_emphasis_WHEN_rendering_Markdown_THEN_an_italic_span_covers_each_example() {

    final Document document = document(span(ITALIC, text("italic")));

    match("*italic*", document);
    match("_italic_", document);
  }
}
