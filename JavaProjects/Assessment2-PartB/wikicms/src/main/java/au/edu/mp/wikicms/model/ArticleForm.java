package au.edu.mp.wikicms.model;

/**
 * Data the browser sends when an admin creates or edits an article.
 *
 * <p>A form object is used instead of binding straight to the Article entity so
 * that the browser supplies only the fields it is allowed to change: the id,
 * author and timestamps stay under the control of the service layer.</p>
 */
public class ArticleForm {

    /** Empty when creating a new article, filled when editing an existing one. */
    private Long id;

    private String title;

    private String content;

    /** Chosen from the category drop-down list. */
    private Long categoryId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}