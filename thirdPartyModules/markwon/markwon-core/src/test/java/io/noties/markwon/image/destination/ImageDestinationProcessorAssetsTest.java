package io.noties.markwon.image.destination;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static io.noties.markwon.image.destination.ImageDestinationProcessorAssets.BASE;
import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class ImageDestinationProcessorAssetsTest {

    private ImageDestinationProcessorAssets processor;

    @Before
    public void before() {
        processor = new ImageDestinationProcessorAssets();
    }

    @Test
    public void GIVEN_a_root_asset_path_WHEN_processing_the_destination_THEN_the_asset_scheme_and_root_path_are_returned() {
        final String path = "/whoam.i";
        assertEquals(
                BASE.substring(0, BASE.length() - 1) + path,
                processor.process(path)
        );
    }

    @Test
    public void GIVEN_an_asset_path_without_a_directory_modifier_WHEN_processing_the_destination_THEN_the_path_is_resolved_under_assets() {
        final String path = "first/second/thi.rd";
        assertEquals(
                BASE + path,
                processor.process(path)
        );
    }

    @Test
    public void GIVEN_an_asset_path_with_dot_segments_WHEN_processing_the_destination_THEN_the_path_is_normalized() {
        final String path = "first/../second/./thi.rd";
        assertEquals(
                BASE + "second/thi.rd",
                processor.process(path)
        );
    }
}