package io.noties.markwon.image;

import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static io.noties.markwon.image.ImageSizeResolverDef.UNIT_EM;
import static io.noties.markwon.image.ImageSizeResolverDef.UNIT_PERCENT;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class ImageSizeResolverDefTest {

    private ImageSizeResolverDef def;

    @Before
    public void before() {
        def = new ImageSizeResolverDef();
    }

    @Test
    public void GIVEN_a_drawable_with_canvas_and_text_dimensions_WHEN_resolving_its_image_size_THEN_both_dimensions_determine_the_bounds() {
        final ImageSize imageSize = new ImageSize(
                new ImageSize.Dimension(50.F, UNIT_PERCENT),
                new ImageSize.Dimension(2.F, UNIT_EM));
        final Drawable result = mock(Drawable.class);
        when(result.getBounds()).thenReturn(new Rect(0, 0, 10, 20));
        final AsyncDrawableLoader loader = mock(AsyncDrawableLoader.class);
        when(loader.placeholder(any(AsyncDrawable.class))).thenReturn(result);

        final AsyncDrawable drawable = new AsyncDrawable("", loader, def, imageSize, null);
        drawable.initWithKnownDimensions(100, 24.F);

        assertEquals(new Rect(0, 0, 50, 48), def.resolveImageSize(drawable));
    }

    @Test
    public void GIVEN_an_image_that_fits_with_no_requested_size_WHEN_resolving_its_size_THEN_the_original_bounds_are_retained() {
        // no image size returns image original bounds
        final Rect rect = new Rect(0, 0, 15, 43);
        assertEquals(rect, def.resolveImageSize(null, rect, 15, Float.NaN));
    }

    @Test
    public void GIVEN_an_image_wider_than_the_canvas_with_no_requested_size_WHEN_resolving_its_size_THEN_it_scales_down_to_the_canvas() {
        // image must be scaled (with ratio) wo fit canvas width
        final Rect rect = new Rect(0, 0, 10, 20);
        assertEquals(
                new Rect(0, 0, 8, 16),
                def.resolveImageSize(
                        null,
                        rect,
                        8,
                        Float.NaN
                )
        );
    }

    @Test
    public void GIVEN_a_percentage_height_without_a_width_WHEN_resolving_image_size_THEN_the_original_bounds_are_retained() {
        final Rect rect = new Rect(1, 2, 3, 4);
        assertEquals(
                rect,
                def.resolveImageSize(
                        new ImageSize(null, new ImageSize.Dimension(100.F, UNIT_PERCENT)),
                        rect,
                        -1,
                        Float.NaN
                )
        );
    }

    @Test
    public void GIVEN_a_percentage_width_WHEN_resolving_image_size_THEN_it_scales_to_the_canvas_and_keeps_the_aspect_ratio() {
        final Rect rect = new Rect(0, 0, 10, 20);
        assertEquals(
                new Rect(0, 0, 50, 100),
                def.resolveImageSize(
                        new ImageSize(new ImageSize.Dimension(50.F, UNIT_PERCENT), null),
                        rect,
                        100,
                        Float.NaN
                )
        );
    }

    @Test
    public void GIVEN_dimensions_with_unknown_units_WHEN_resolving_image_size_THEN_the_dimensions_are_treated_as_pixels() {
        final Rect rect = new Rect(0, 0, 22, 33);
        assertEquals(
                new Rect(0, 0, 7, 9),
                def.resolveImageSize(
                        new ImageSize(new ImageSize.Dimension(7, "width"), new ImageSize.Dimension(9, "height")),
                        rect,
                        90,
                        Float.NaN
                )
        );
    }

    @Test
    public void GIVEN_width_and_height_in_em_units_WHEN_resolving_image_size_THEN_both_dimensions_scale_with_text_size() {
        final Rect rect = new Rect(0, 0, 100, 200);
        assertEquals(
                new Rect(0, 0, 20, 40),
                def.resolveImageSize(
                        new ImageSize(new ImageSize.Dimension(2.f, UNIT_EM), new ImageSize.Dimension(4.F, UNIT_EM)),
                        rect,
                        999,
                        10.F
                )
        );
    }

    @Test
    public void GIVEN_only_a_width_in_em_units_WHEN_resolving_image_size_THEN_the_width_scales_with_text_size_and_keeps_the_aspect_ratio() {
        final Rect rect = new Rect(0, 0, 15, 30);
        assertEquals(
                new Rect(0, 0, 10, 20),
                def.resolveImageSize(
                        new ImageSize(new ImageSize.Dimension(1.F, UNIT_EM), null),
                        rect,
                        42,
                        10.F
                )
        );
    }

    @Test
    public void GIVEN_only_an_absolute_height_WHEN_resolving_image_size_THEN_the_width_follows_the_aspect_ratio() {
        final Rect rect = new Rect(0, 0, 50, 25);
        assertEquals(
                new Rect(0, 0, 100, 50),
                def.resolveImageSize(
                        new ImageSize(null, new ImageSize.Dimension(50, "px")),
                        rect,
                        200,
                        Float.NaN
                )
        );
    }

    @Test
    public void GIVEN_only_a_height_in_em_units_WHEN_resolving_image_size_THEN_the_height_scales_with_text_size_and_keeps_the_aspect_ratio() {
        final Rect rect = new Rect(0, 0, 4, 12);
        assertEquals(
                new Rect(0, 0, 10, 30),
                def.resolveImageSize(
                        new ImageSize(null, new ImageSize.Dimension(3.F, UNIT_EM)),
                        rect,
                        40,
                        10.F
                )
        );
    }
}
