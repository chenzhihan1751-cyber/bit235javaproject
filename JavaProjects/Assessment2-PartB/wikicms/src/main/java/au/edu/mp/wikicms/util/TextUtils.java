package au.edu.mp.wikicms.util;

/**
 * Small text helpers used by the views and by the service layer.
 */
public final class TextUtils {

    private TextUtils() {
        // Utility class: never instantiated.
    }

    /**
     * Shorten a body of text for a preview card.
     *
     * <p>Whitespace is collapsed first so a paragraph break does not waste the
     * preview budget. The cut is moved back to the previous space when that
     * leaves a reasonable amount of text, which stops a word being sliced in
     * half. An ellipsis marks that the text continues.</p>
     *
     * @param text      full text, may be null
     * @param maxLength maximum number of characters before the ellipsis
     * @return the preview, never null
     */
    public static String summarise(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        String flat = text.replaceAll("\\s+", " ").trim();
        if (flat.length() <= maxLength) {
            return flat;
        }
        String cut = flat.substring(0, maxLength);
        int lastSpace = cut.lastIndexOf(' ');
        if (lastSpace > maxLength / 2) {
            cut = cut.substring(0, lastSpace);
        }
        return cut.trim() + "...";
    }
}