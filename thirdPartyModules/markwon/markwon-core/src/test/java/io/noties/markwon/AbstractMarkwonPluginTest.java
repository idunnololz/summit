package io.noties.markwon;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class AbstractMarkwonPluginTest {

    @Test
    public void GIVEN_Markdown_and_the_base_plugin_WHEN_preprocessing_the_Markdown_THEN_the_input_is_returned() {
        // returns supplied argument (no-op)

        final String[] input = {
                "hello",
                "!\nworld___-976"
        };

        for (String s : input) {
            assertEquals(s, new AbstractMarkwonPlugin() {
            }.processMarkdown(s));
        }
    }
}