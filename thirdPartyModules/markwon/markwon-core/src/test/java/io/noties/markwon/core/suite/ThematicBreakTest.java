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
public class ThematicBreakTest extends BaseSuiteTest {

  @Test
  public void GIVEN_common_thematic_break_markers_WHEN_rendering_Markdown_THEN_a_thematic_break_span_is_produced() {

    final Document document = document(
      span(THEMATIC_BREAK, text("\u00a0"))
    );

    match("---", document);
    match("----", document);
    match("***", document);
  }
}
