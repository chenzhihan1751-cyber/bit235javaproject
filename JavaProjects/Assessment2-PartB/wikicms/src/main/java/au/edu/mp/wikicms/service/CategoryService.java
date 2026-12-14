package au.edu.mp.wikicms.service;

import au.edu.mp.wikicms.model.Category;
import au.edu.mp.wikicms.model.CategoryForm;
import au.edu.mp.wikicms.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for categories.
 */
@Service
public class CategoryService {

    private static final int MIN_NAME_LENGTH = 3;
    private static final int MAX_NAME_LENGTH = 60;
    private static final int MAX_DESCRIPTION_LENGTH = 255;

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /** Alphabetical list. */
    @Transactional(readOnly = true)
    public List<Category> listAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    /**
     * Load one category.
     *
     * @throws FormValidationException when the id does not exist
     */
    @Transactional(readOnly = true)
    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Category " + id + " was not found."));
    }

    /**
     * Create a category after checking the name.
     *
     * @throws FormValidationException when the name is empty, too long or taken
     */
    @Transactional
    public Category create(CategoryForm form) {
        String name = form.getName() == null ? "" : form.getName().trim();
        String description = form.getDescription() == null ? "" : form.getDescription().trim();

        if (name.isEmpty()) {
            throw new FormValidationException("name", "A category name is required.");
        }
        if (name.length() < MIN_NAME_LENGTH) {
            throw new FormValidationException("name",
                    "The name needs at least " + MIN_NAME_LENGTH + " characters.");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new FormValidationException("name",
                    "The name can be at most " + MAX_NAME_LENGTH + " characters.");
        }
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new FormValidationException("description",
                    "The description can be at most " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        if (name.contains("<") || name.contains(">")) {
            throw new FormValidationException("name", "The name cannot contain angle brackets.");
        }
        if (categoryRepository.findByNameIgnoreCase(name).isPresent()) {
            throw new FormValidationException("name", "That category already exists.");
        }

        return categoryRepository.save(new Category(name, description));
    }
}