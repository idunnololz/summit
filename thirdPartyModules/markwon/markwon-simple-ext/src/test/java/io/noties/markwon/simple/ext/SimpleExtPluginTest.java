package io.noties.markwon.simple.ext;

import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.text.style.SubscriptSpan;
import android.text.style.SuperscriptSpan;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import io.noties.markwon.Markwon;
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class SimpleExtPluginTest {

    @Test
    public void GIVEN_subscript_nested_superscript_and_strikethrough_syntax_WHEN_rendering_Markdown_THEN_each_style_covers_its_own_range() {
        final Markwon markwon = Markwon.builder(RuntimeEnvironment.getApplication())
                .usePlugin(StrikethroughPlugin.create())
                .usePlugin(SimpleExtPlugin.create().addExtension(1, '^', (c, p) -> new SuperscriptSpan()))
                .usePlugin(SimpleExtPlugin.create().addExtension(1, '~', (c, p) -> new SubscriptSpan()))
                .build();

        final Spanned rendered = markwon.toMarkdown("a ~b ^c^~ ~~d~~");

        assertEquals("a b c d", rendered.toString());
        assertSpan(rendered, SubscriptSpan.class, 2, 5);
        assertSpan(rendered, SuperscriptSpan.class, 4, 5);
        assertSpan(rendered, StrikethroughSpan.class, 6, 7);
    }

    @Test
    public void GIVEN_short_escaped_unmatched_and_complete_delimiter_runs_WHEN_rendering_Markdown_THEN_only_the_complete_pair_applies_a_span() {
        final Markwon markwon = Markwon.builder(RuntimeEnvironment.getApplication())
                .usePlugin(SimpleExtPlugin.create().addExtension(2, '^', (c, p) -> new SuperscriptSpan()))
                .build();

        final Spanned rendered = markwon.toMarkdown("^^ok^^ ^short^ \\^^escaped ^^open");

        assertEquals("ok ^short^ ^^escaped ^^open", rendered.toString());
        assertSpan(rendered, SuperscriptSpan.class, 0, 2);
    }

    private static void assertSpan(Spanned rendered, Class<?> type, int start, int end) {
        final Object[] spans = rendered.getSpans(0, rendered.length(), type);
        assertEquals(1, spans.length);
        assertEquals(start, rendered.getSpanStart(spans[0]));
        assertEquals(end, rendered.getSpanEnd(spans[0]));
    }
}
