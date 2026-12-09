package vn.iotstar.catalog;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.catalog.CatalogViews.CategoryView;
import vn.iotstar.storage.FileSystemStorageService;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categories;
    private final FileSystemStorageService storage;

    public CategoryService(CategoryRepository categories, FileSystemStorageService storage) {
        this.categories = categories;
        this.storage = storage;
    }

    public List<CategoryView> list() {
        return categories.findByCategoryNameContainingOrderByCategoryIdAsc("", Pageable.unpaged())
                .map(CategoryView::of).getContent();
    }

    public CategoryView get(Long id) {
        return CategoryView.of(find(id, HttpStatus.NOT_FOUND, "Thất bại"));
    }

    @Transactional
    public CategoryView add(String name, MultipartFile image) {
        String categoryName = validateName(name);
        if (categories.existsByCategoryName(categoryName)) {
            throw duplicate();
        }
        String icon = image == null || image.isEmpty() ? null : storage.store(image);
        Category added = save(new Category(categoryName, icon));
        return CategoryView.summary(added, null);
    }

    @Transactional
    public CategoryView update(Long id, String name, MultipartFile image) {
        Category category = find(id, HttpStatus.BAD_REQUEST, "Không tìm thấy Category");
        String categoryName = validateName(name);
        if (categories.existsByCategoryNameAndCategoryIdNot(categoryName, id)) {
            throw duplicate();
        }
        String icon = category.getIcon();
        if (image != null && !image.isEmpty()) {
            String previous = icon;
            icon = storage.store(image);
            storage.deleteAfterCommit(previous);
        }
        category.changeDetails(categoryName, icon);
        return CategoryView.of(save(category));
    }

    @Transactional
    public CategoryView delete(Long id) {
        Category category = find(id, HttpStatus.BAD_REQUEST, "Không tìm thấy Category");
        CategoryView deleted = CategoryView.of(category);
        storage.deleteAfterCommit(category.getIcon());
        category.getProducts().forEach(product -> storage.deleteAfterCommit(product.getImages()));
        categories.delete(category);
        return deleted;
    }

    private Category find(Long id, HttpStatus status, String message) {
        return categories.findById(id).orElseThrow(() -> new CatalogException(status, message));
    }

    private Category save(Category category) {
        try {
            return categories.saveAndFlush(category);
        } catch (DataIntegrityViolationException exception) {
            throw duplicate();
        }
    }

    private String validateName(String value) {
        String name = value.strip();
        if (name.isBlank() || name.length() > 100) {
            throw new CatalogException(HttpStatus.BAD_REQUEST, "Tên danh mục phải có từ 1 đến 100 ký tự.");
        }
        return name;
    }

    private CatalogException duplicate() {
        return new CatalogException(HttpStatus.BAD_REQUEST, "Category đã tồn tại trong hệ thống");
    }
}
