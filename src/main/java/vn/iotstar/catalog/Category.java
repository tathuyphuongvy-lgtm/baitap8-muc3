package vn.iotstar.catalog;

import javax.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categoryId;

    @Version
    private Long version;

    @Column(nullable = false, length = 100, unique = true)
    private String categoryName;

    @Column(length = 100)
    private String icon;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("productId ASC")
    private List<Product> products = new ArrayList<>();

    protected Category() {}

    Category(String categoryName, String icon) {
        changeDetails(categoryName, icon);
    }

    void changeDetails(String categoryName, String icon) {
        this.categoryName = categoryName;
        this.icon = icon;
    }

    Long getCategoryId() { return categoryId; }
    String getCategoryName() { return categoryName; }
    String getIcon() { return icon; }
    List<Product> getProducts() { return products; }
}
