package au.edu.mp.wikicms.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the preview text used on the home page cards.
 */
class TextUtilsTest {

    @Test
    @DisplayName("short text is returned unchanged")
    void shortTextIsUnchanged() {
        assertEquals("Plenty of room", TextUtils.summarise("Plenty of room", 140));
    }

    @Test
    @DisplayName("long text is cut and ends with an ellipsis")
    void longTextIsCut() {
        String text = "word ".repeat(60);
        String summary = TextUtils.summarise(text, 40);

        assertTrue(summary.endsWith("..."));
        assertTrue(summary.length() <= 43, "the preview should stay near the limit");
    }

    @Test
    @DisplayName("null and blank text produce an empty preview")
    void nullTextIsEmpty() {
        assertEquals("", TextUtils.summarise(null, 140));
        assertEquals("", TextUtils.summarise("   ", 140));
    }

    @Test
    @DisplayName("line breaks are collapsed into single spaces")
    void whitespaceIsCollapsed() {
        assertEquals("one two three", TextUtils.summarise("one\n\ntwo    three", 140));
    }
}