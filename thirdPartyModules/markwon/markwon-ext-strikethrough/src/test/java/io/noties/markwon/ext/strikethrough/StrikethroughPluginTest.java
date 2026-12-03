package io.noties.markwon.ext.strikethrough;

import android.text.Spanned;
import android.text.style.StrikethroughSpan;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.strikethrough.Strikethrough;
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension;
import org.commonmark.parser.Parser;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import io.noties.markwon.Markwon;
import io.noties.markwon.MarkwonConfiguration;
import io.noties.markwon.MarkwonSpansFactory;
import io.noties.markwon.MarkwonVisitor;
import io.noties.markwon.RenderProps;
import io.noties.markwon.SpanFactory;
import io.noties.markwon.core.CorePlugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class StrikethroughPluginTest {

    @Test
    public void GIVEN_the_strikethrough_plugin_WHEN_configuring_the_parser_THEN_the_GFM_extension_is_registered() {
        // configure parser is called with proper parser extension

        final StrikethroughPlugin plugin = StrikethroughPlugin.create();
        final Parser.Builder parserBuilder = mock(Parser.Builder.class);
        plugin.configureParser(parserBuilder);

        //noinspection unchecked
        final ArgumentCaptor<Iterable<Extension>> captor = ArgumentCaptor.forClass(Iterable.class);

        //noinspection unchecked
        verify(parserBuilder, times(1)).extensions(captor.capture());

        final List<Extension> list = new ArrayList<>();
        captor.getValue().forEach(list::add);
        assertEquals(1, list.size());

        assertTrue(list.get(0) instanceof StrikethroughExtension);
    }

    @Test
    public void GIVEN_the_strikethrough_plugin_WHEN_configuring_span_factories_THEN_the_factory_creates_strikethrough_spans() {
        // strikethrough has proper spanFactory registered

        final StrikethroughPlugin plugin = StrikethroughPlugin.create();
        final MarkwonSpansFactory.Builder spansFactoryBuilder = mock(MarkwonSpansFactory.Builder.class);
        plugin.configureSpansFactory(spansFactoryBuilder);

        final ArgumentCaptor<SpanFactory> captor = ArgumentCaptor.forClass(SpanFactory.class);

        verify(spansFactoryBuilder, times(1))
                .setFactory(eq(Strikethrough.class), captor.capture());

        assertTrue(captor.getValue().getSpans(mock(MarkwonConfiguration.class), mock(RenderProps.class)) instanceof StrikethroughSpan);
    }

    @Test
    public void GIVEN_the_strikethrough_plugin_WHEN_configuring_the_visitor_THEN_a_strikethrough_node_visitor_is_registered() {
        // visit has strikethrough node visitor registered

        final StrikethroughPlugin plugin = StrikethroughPlugin.create();
        final MarkwonVisitor.Builder visitorBuilder = mock(MarkwonVisitor.Builder.class);
        plugin.configureVisitor(visitorBuilder);

        final ArgumentCaptor<MarkwonVisitor.NodeVisitor> captor =
                ArgumentCaptor.forClass(MarkwonVisitor.NodeVisitor.class);

        //noinspection unchecked
        verify(visitorBuilder, times(1)).on(eq(Strikethrough.class), captor.capture());

        assertNotNull(captor.getValue());
    }

    @Test
    public void GIVEN_two_struck_phrases_WHEN_rendering_Markdown_THEN_strikethrough_spans_cover_both_phrases() {

        final String input = "Hello ~~strike~~ and ~~through~~";

        final Markwon markwon = Markwon.builder(RuntimeEnvironment.getApplication())
                .usePlugin(CorePlugin.create())
                .usePlugin(StrikethroughPlugin.create())
                .build();

        final Spanned rendered = markwon.toMarkdown(input);
        assertEquals("Hello strike and through", rendered.toString());
        assertEquals(2, rendered.getSpans(0, rendered.length(), StrikethroughSpan.class).length);
        assertStrikethrough(rendered, 6, 12);
        assertStrikethrough(rendered, 17, 24);
    }

    private static void assertStrikethrough(Spanned rendered, int start, int end) {
        final StrikethroughSpan[] spans = rendered.getSpans(start, end, StrikethroughSpan.class);
        assertEquals(1, spans.length);
        assertEquals(start, rendered.getSpanStart(spans[0]));
        assertEquals(end, rendered.getSpanEnd(spans[0]));
    }
}
