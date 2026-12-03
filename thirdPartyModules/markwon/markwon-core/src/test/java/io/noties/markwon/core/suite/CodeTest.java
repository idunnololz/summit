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
public class CodeTest extends BaseSuiteTest {

  /*
  ```java
  final String s = null;
  ```
  ```html
  <html></html>
  ```
  ```
  nothing here
  ```
   */

  @Test
  public void GIVEN_several_code_blocks_WHEN_rendering_Markdown_THEN_each_block_has_a_separate_multiline_code_span() {

    final Document document = document(
      span(CODE,
        args("multiline", true),
        text("\u00a0\nfinal String s = null;\n\u00a0")),
      text("\n\n"),
      span(CODE,
        args("multiline", true),
        text("\u00a0\n<html></html>\n\u00a0")),
      text("\n\n"),
      span(CODE,
        args("multiline", true),
        text("\u00a0\nnothing here\n\u00a0"))
    );

    matchInput("code-blocks.md", document);
  }

  @Test
  public void GIVEN_inline_code_WHEN_rendering_Markdown_THEN_a_padded_single_line_code_span_is_applied() {

    final Document document = document(
      span(CODE, args("multiline", false), text("\u00a0code\u00a0"))
    );

    match("`code`", document);
  }

  @Test
  public void GIVEN_one_code_block_WHEN_rendering_Markdown_THEN_a_padded_multiline_code_span_is_applied() {

    final Document document = document(
      span(CODE, args("multiline", true), text("\u00a0\ncode block\n\u00a0"))
    );

    matchInput("single-code-block.md", document);
  }
}
