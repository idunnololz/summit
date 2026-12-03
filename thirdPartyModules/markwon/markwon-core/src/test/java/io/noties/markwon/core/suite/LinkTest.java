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
public class LinkTest extends BaseSuiteTest {

  @Test
  public void GIVEN_a_Markdown_link_WHEN_rendering_Markdown_THEN_a_link_span_retains_the_destination() {

    final Document document = document(
      span(LINK, args("href", "#href"), text("link"))
    );

    match("[link](#href)", document);
  }
}
