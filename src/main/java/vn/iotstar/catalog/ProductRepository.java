package vn.iotstar.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByOrderByProductIdAsc();

    boolean existsByProductName(String productName);
}
