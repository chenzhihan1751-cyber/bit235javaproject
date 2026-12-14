package au.edu.mp.wikicms.model;

/**
 * Read-only view data for one card on the Categories page.
 *
 * <p>The Category entity owns a lazy list of articles. Counting through that
 * list on a template would fire one query per category, so the controller asks
 * the service for the number instead and passes this small record to Thymeleaf.
 * A record is used because the card is a value: once built it never changes.</p>
 *
 * @param id           category id, used in the link
 * @param name         category name
 * @param description  one-line description
 * @param articleCount how many articles the category holds
 */
public record CategoryCard(Long id, String name, String description, long articleCount) {
}