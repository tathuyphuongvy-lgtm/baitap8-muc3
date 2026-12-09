package vn.iotstar.catalog;

import javax.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "Products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @Column(nullable = false, length = 500, unique = true)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal unitPrice;

    @Column(length = 200)
    private String images;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discount;

    @Column(nullable = false)
    private LocalDateTime createDate;

    @Column(nullable = false)
    private short status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    protected Product() {}

    Product(String productName, int quantity, BigDecimal unitPrice, String images, String description,
            BigDecimal discount, short status, Category category) {
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.images = images;
        this.description = description;
        this.discount = discount;
        this.createDate = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        this.status = status;
        this.category = category;
    }

    Long getProductId() { return productId; }
    String getProductName() { return productName; }
    int getQuantity() { return quantity; }
    BigDecimal getUnitPrice() { return unitPrice; }
    String getImages() { return images; }
    String getDescription() { return description; }
    BigDecimal getDiscount() { return discount; }
    LocalDateTime getCreateDate() { return createDate; }
    short getStatus() { return status; }
}
