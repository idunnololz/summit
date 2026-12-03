package io.noties.markwon;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class PropTest {

    // get
    // get with default
    // require
    // set
    // clear

    private RenderProps props;
    private Prop<Boolean> prop;

    @Before
    public void before() {
        props = mock(RenderProps.class);
        prop = new Prop<>("a prop");
    }

    @Test
    public void GIVEN_a_property_and_render_properties_WHEN_getting_its_value_THEN_the_lookup_delegates_to_render_properties() {

        prop.get(props);

        verify(props, times(1)).get(eq(prop));
    }

    @Test
    public void GIVEN_a_property_and_a_default_value_WHEN_getting_its_value_THEN_the_lookup_delegates_with_the_default() {

        prop.get(props, false);

        verify(props, times(1)).get(eq(prop), eq(false));
    }

    @Test
    public void GIVEN_a_property_and_render_properties_WHEN_requiring_its_value_THEN_the_lookup_delegates_to_render_properties() {
        // require is a bit different as `require` has no place in renderProps
        // instead a Prop will throw an exception if requested prop is not in props

        when(props.get(eq(prop))).thenReturn(true);

        prop.require(props);

        verify(props, times(1)).get(eq(prop));
    }

    @Test
    public void GIVEN_a_property_and_a_value_WHEN_setting_the_value_THEN_the_update_delegates_to_render_properties() {

        prop.set(props, true);

        verify(props, times(1)).set(eq(prop), eq(true));
    }

    @Test
    public void GIVEN_a_property_and_render_properties_WHEN_clearing_the_property_THEN_the_removal_delegates_to_render_properties() {

        prop.clear(props);

        verify(props, times(1)).clear(eq(prop));
    }

    @Test
    public void GIVEN_an_unset_property_WHEN_requiring_its_value_THEN_a_null_pointer_exception_is_thrown() {

        try {
            prop.require(props);
            fail();
        } catch (NullPointerException e) {
            assertTrue(true);
        }
    }

    @Test
    public void GIVEN_the_Prop_class_WHEN_inspecting_it_THEN_it_declares_equals_and_hashCode() {
        try {
            Prop.class.getDeclaredMethod("hashCode");
            Prop.class.getDeclaredMethod("equals", Object.class);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
}