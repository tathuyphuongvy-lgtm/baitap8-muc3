package vn.iotstar.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface CategoryRepository extends JpaRepository<Category, Long> {
    @EntityGraph(attributePaths = "products")
    Page<Category> findByCategoryNameContainingOrderByCategoryIdAsc(String name, Pageable pageable);

    boolean existsByCategoryName(String name);

    boolean existsByCategoryNameAndCategoryIdNot(String name, Long categoryId);
}
