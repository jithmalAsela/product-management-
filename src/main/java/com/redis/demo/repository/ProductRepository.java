package com.redis.demo.repository;

import com.redis.demo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Long> {

    // Find products by category
    List<Product> findByCategory(String category);

    // Find products by name containing keyword (case-insensitive)
    List<Product> findByNameContainingIgnoreCase(String keyword);

    // Find products with price less than or equal to given price
    List<Product> findByPriceLessThanEqual(BigDecimal maxPrice);

    // Find products with price between min and max
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    // Find products with quantity greater than 0
    List<Product> findByQuantityGreaterThan(Integer quantity);

    // Custom query using JPQL
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.price <= :maxPrice")
    List<Product> findByCategoryAndMaxPrice(String category, BigDecimal maxPrice);

    // Find products ordered by price ascending
    List<Product> findAllByOrderByPriceAsc();

    // Find products ordered by price descending
    List<Product> findAllByOrderByPriceDesc();
}
