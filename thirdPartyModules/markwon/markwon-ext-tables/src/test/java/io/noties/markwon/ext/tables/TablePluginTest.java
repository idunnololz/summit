package io.noties.markwon.ext.tables;

import android.text.Spanned;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Comparator;

import io.noties.markwon.Markwon;
import io.noties.markwon.core.spans.LinkSpan;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class TablePluginTest {

    @Test
    public void GIVEN_an_aligned_table_with_an_indented_row_WHEN_rendering_Markdown_THEN_cell_content_and_spans_are_preserved() {
        final Markwon markwon = Markwon.builder(RuntimeEnvironment.getApplication())
                .usePlugin(TablePlugin.create(RuntimeEnvironment.getApplication()))
                .build();

        final Spanned rendered = markwon.toMarkdown(
                "Before\n\n| Name | Count | Note |\n| :--- | :---: | ---: |\n"
                        + "  | [item](https://example.org) | 2 | x\\|y |\n\nAfter");

        final TableSpan[] tables = rendered.getSpans(0, rendered.length(), TableSpan.class);
        final TableRowSpan[] rows = rendered.getSpans(0, rendered.length(), TableRowSpan.class);
        assertEquals(1, tables.length);
        assertEquals(2, rows.length);
        Arrays.sort(rows, Comparator.comparingInt(rendered::getSpanStart));

        final int tableStart = rendered.getSpanStart(tables[0]);
        final int tableEnd = rendered.getSpanEnd(tables[0]);
        assertEquals("Before", rendered.subSequence(0, tableStart).toString().trim());
        assertEquals("After", rendered.subSequence(tableEnd, rendered.length()).toString().trim());
        assertEquals(tableStart, rendered.getSpanStart(rows[0]));
        assertEquals(tableEnd, rendered.getSpanEnd(rows[1]));

        assertEquals(3, rows[0].getCells().size());
        assertCell(rows[0], 0, TableRowSpan.ALIGN_LEFT, "Name");
        assertCell(rows[0], 1, TableRowSpan.ALIGN_CENTER, "Count");
        assertCell(rows[0], 2, TableRowSpan.ALIGN_RIGHT, "Note");
        assertEquals(3, rows[1].getCells().size());
        assertCell(rows[1], 0, TableRowSpan.ALIGN_LEFT, "item");
        assertCell(rows[1], 1, TableRowSpan.ALIGN_CENTER, "2");
        assertCell(rows[1], 2, TableRowSpan.ALIGN_RIGHT, "x|y");

        final Spanned linkCell = (Spanned) rows[1].getCells().get(0).getText();
        final LinkSpan[] links = linkCell.getSpans(0, linkCell.length(), LinkSpan.class);
        assertEquals(1, links.length);
        assertEquals("https://example.org", links[0].getLink());
        assertEquals(0, linkCell.getSpanStart(links[0]));
        assertEquals(linkCell.length(), linkCell.getSpanEnd(links[0]));
    }

    private static void assertCell(TableRowSpan row, int index, int alignment, String text) {
        final TableRowSpan.Cell cell = row.getCells().get(index);
        assertEquals(alignment, cell.getAlignment());
        assertEquals(text, cell.getText().toString());
    }
}
