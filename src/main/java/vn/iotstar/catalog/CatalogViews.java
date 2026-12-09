package vn.iotstar.catalog;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class CatalogViews {
    private CatalogViews() {}

    public record CategoryView(Long categoryId, String categoryName, String icon, List<ProductView> products) {
        static CategoryView of(Category category) {
            return summary(category, category.getProducts().stream().map(ProductView::of).toList());
        }

        static CategoryView summary(Category category, List<ProductView> products) {
            return new CategoryView(category.getCategoryId(), category.getCategoryName(), category.getIcon(), products);
        }
    }

    public record ProductView(Long productId, String productName, int quantity, BigDecimal unitPrice, String images,
                              String description, BigDecimal discount, LocalDateTime createDate, short status) {
        static ProductView of(Product product) {
            return new ProductView(product.getProductId(), product.getProductName(), product.getQuantity(),
                    product.getUnitPrice(), product.getImages(), product.getDescription(), product.getDiscount(),
                    product.getCreateDate(), product.getStatus());
        }
    }
}
