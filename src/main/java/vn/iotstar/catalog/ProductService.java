package vn.iotstar.catalog;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.catalog.CatalogViews.ProductView;
import vn.iotstar.storage.FileSystemStorageService;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final FileSystemStorageService storage;

    public ProductService(ProductRepository products, CategoryRepository categories, FileSystemStorageService storage) {
        this.products = products;
        this.categories = categories;
        this.storage = storage;
    }

    public List<ProductView> list() {
        return products.findAllByOrderByProductIdAsc().stream().map(ProductView::of).toList();
    }

    @Transactional
    public ProductView add(Input input, MultipartFile image) {
        String name = validText(input.productName(), 500, "tên sản phẩm");
        String description = validText(input.description(), 500, "mô tả");
        if (input.unitPrice().signum() < 0 || input.unitPrice().scale() > 2
                || input.unitPrice().compareTo(new BigDecimal("999999999999.99")) > 0 || input.quantity() < 0) {
            throw badRequest("Kiểm tra lại đơn giá và số lượng.");
        }
        if (input.discount().signum() < 0 || input.discount().compareTo(BigDecimal.valueOf(100)) > 0
                || input.discount().scale() > 2) {
            throw badRequest("Mức giảm giá phải từ 0 đến 100 và có tối đa 2 chữ số thập phân.");
        }
        Category category = categories.findById(input.categoryId())
                .orElseThrow(() -> badRequest("Không tìm thấy Category"));
        if (products.existsByProductName(name)) {
            throw duplicate();
        }
        String filename = image == null || image.isEmpty() ? null : storage.store(image);
        var product = new Product(name, input.quantity(), input.unitPrice(), filename, description,
                input.discount(), input.status(), category);
        try {
            return ProductView.of(products.saveAndFlush(product));
        } catch (DataIntegrityViolationException exception) {
            throw badRequest("Tên sản phẩm đã tồn tại hoặc danh mục vừa thay đổi.");
        }
    }

    private String validText(String value, int limit, String field) {
        String text = value.strip();
        if (text.isBlank() || text.length() > limit) {
            throw badRequest("Kiểm tra lại " + field + ".");
        }
        return text;
    }

    private CatalogException duplicate() {
        return badRequest("Sản phẩm này đã tồn tại trong hệ thống");
    }

    private CatalogException badRequest(String message) {
        return new CatalogException(HttpStatus.BAD_REQUEST, message);
    }

    public record Input(String productName, int quantity, BigDecimal unitPrice, String description,
                        BigDecimal discount, short status, Long categoryId) {}
}
