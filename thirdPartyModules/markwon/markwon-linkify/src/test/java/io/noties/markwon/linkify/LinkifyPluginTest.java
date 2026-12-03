package io.noties.markwon.linkify;

import android.text.Spanned;
import android.text.util.Linkify;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import io.noties.markwon.Markwon;
import io.noties.markwon.core.spans.LinkSpan;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class LinkifyPluginTest {

    @Test
    public void GIVEN_plain_URLs_email_Markdown_links_and_code_WHEN_rendering_with_compat_linkification_THEN_only_the_expected_links_receive_spans_at_their_offsets() {
        final Markwon markwon = Markwon.builder(RuntimeEnvironment.getApplication())
                .usePlugin(LinkifyPlugin.Companion.create(Linkify.WEB_URLS | Linkify.EMAIL_ADDRESSES, true))
                .build();

        final Spanned rendered = markwon.toMarkdown(
                "[label](https://example.org) (www.example.com), me@example.net `https://example.edu`");

        assertEquals("label (www.example.com), me@example.net \u00a0https://example.edu\u00a0", rendered.toString());
        assertEquals(3, rendered.getSpans(0, rendered.length(), LinkSpan.class).length);
        assertLink(rendered, "label", "https://example.org");
        assertLink(rendered, "www.example.com", "https://www.example.com");
        assertLink(rendered, "me@example.net", "mailto:me@example.net");
    }

    @Test
    public void GIVEN_a_bare_email_and_URL_WHEN_rendering_with_the_web_only_mask_THEN_only_the_URL_is_linked() {
        final Markwon markwon = Markwon.builder(RuntimeEnvironment.getApplication())
                .usePlugin(LinkifyPlugin.Companion.create(Linkify.WEB_URLS, true))
                .build();

        final Spanned rendered = markwon.toMarkdown("me@example.net https://example.org");

        assertEquals("me@example.net https://example.org", rendered.toString());
        assertEquals(1, rendered.getSpans(0, rendered.length(), LinkSpan.class).length);
        assertLink(rendered, "https://example.org", "https://example.org");
    }

    private static void assertLink(Spanned rendered, String label, String destination) {
        final int start = rendered.toString().indexOf(label);
        final int end = start + label.length();
        final LinkSpan[] spans = rendered.getSpans(start, end, LinkSpan.class);
        assertEquals(1, spans.length);
        assertEquals(start, rendered.getSpanStart(spans[0]));
        assertEquals(end, rendered.getSpanEnd(spans[0]));
        assertEquals(destination, spans[0].getLink());
    }
}
