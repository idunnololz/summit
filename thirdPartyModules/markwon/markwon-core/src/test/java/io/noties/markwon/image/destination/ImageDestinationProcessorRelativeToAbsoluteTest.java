package io.noties.markwon.image.destination;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class ImageDestinationProcessorRelativeToAbsoluteTest {

    @Test
    public void GIVEN_a_malformed_base_URL_WHEN_resolving_a_destination_THEN_the_original_destination_is_returned() {
        final ImageDestinationProcessorRelativeToAbsolute processor = new ImageDestinationProcessorRelativeToAbsolute("!@#$%^&*(");
        final String destination = "../hey.there.html";
        assertEquals(destination, processor.process(destination));
    }

    @Test
    public void GIVEN_a_root_relative_destination_WHEN_resolving_against_a_base_URL_THEN_it_uses_the_origin_root() {
        final ImageDestinationProcessorRelativeToAbsolute processor = new ImageDestinationProcessorRelativeToAbsolute("https://ro.ot/hello/");
        final String url = "/index.html";
        assertEquals("https://ro.ot/index.html", processor.process(url));
    }

    @Test
    public void GIVEN_a_relative_destination_in_the_same_directory_WHEN_resolving_against_a_base_URL_THEN_it_uses_the_base_directory() {
        final ImageDestinationProcessorRelativeToAbsolute processor = new ImageDestinationProcessorRelativeToAbsolute("https://ro.ot/hello/");
        final String url = "./.htaccess";
        assertEquals("https://ro.ot/hello/.htaccess", processor.process(url));
    }

    @Test
    public void GIVEN_a_destination_with_a_parent_segment_WHEN_resolving_against_a_base_URL_THEN_it_uses_the_parent_directory() {
        final ImageDestinationProcessorRelativeToAbsolute processor = new ImageDestinationProcessorRelativeToAbsolute("http://ro.ot/first/second/");
        final String url = "../cat.JPG";
        assertEquals("http://ro.ot/first/cat.JPG", processor.process(url));
    }

    @Test
    public void GIVEN_directory_changes_inside_a_destination_WHEN_resolving_against_a_base_URL_THEN_path_segments_are_normalized() {
        final ImageDestinationProcessorRelativeToAbsolute processor = new ImageDestinationProcessorRelativeToAbsolute("http://ro.ot/first/");
        final String url = "../first/../second/./thi.rd";
        assertEquals(
                "http://ro.ot/second/thi.rd",
                processor.process(url)
        );
    }

    @Test
    public void GIVEN_a_destination_with_query_arguments_WHEN_resolving_against_a_base_URL_THEN_the_query_arguments_are_preserved() {
        final ImageDestinationProcessorRelativeToAbsolute processor = new ImageDestinationProcessorRelativeToAbsolute("http://ro.ot/first/");
        final String url = "../index.php?ROOT=1";
        assertEquals(
                "http://ro.ot/index.php?ROOT=1",
                processor.process(url)
        );
    }
}