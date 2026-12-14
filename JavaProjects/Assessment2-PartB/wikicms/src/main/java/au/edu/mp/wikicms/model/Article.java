package au.edu.mp.wikicms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import au.edu.mp.wikicms.util.TextUtils;

import java.time.LocalDateTime;

/**
 * A wiki article: the main content unit of the application.
 *
 * <p>Relationship: many Articles belong to one Category. The @JoinColumn below
 * creates the category_id foreign key in the articles table.</p>
 */
@Entity
@Table(name = "articles")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    /** Body text. CLOB because an article can be longer than 255 characters. */
    @Column(nullable = false, columnDefinition = "CLOB")
    private String content;

    /** Many articles -> one category. Lazy so a list page does not load bodies. */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /** Username of the admin who wrote the article, shown on the article page. */
    @Column(name = "author_name", length = 80)
    private String authorName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Required by JPA. */
    protected Article() {
    }

    public Article(String title, String content, Category category, String authorName) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.authorName = authorName;
    }

    /** JPA lifecycle callback: stamp the creation time before the first INSERT. */
    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** JPA lifecycle callback: stamp the edit time before every UPDATE. */
    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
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

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Preview text used by the article cards on the home page.
     *
     * <p>@Transient marks this as a calculated value: JPA must not create a
     * column for it.</p>
     */
    @Transient
    public String getSummary() {
        return TextUtils.summarise(content, 140);
    }

    /**
     * True once the article has been changed after it was created.
     *
     * <p>The article page uses this to show an "updated" date only when there is
     * one. The timestamps are set by the JPA lifecycle callbacks above, so a new
     * article has the same value in both fields.</p>
     */
    @Transient
    public boolean isEdited() {
        return createdAt != null && updatedAt != null && updatedAt.isAfter(createdAt);
    }
}