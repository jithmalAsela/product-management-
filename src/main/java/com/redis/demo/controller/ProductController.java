package com.redis.demo.controller;

import com.redis.demo.dto.ProductDTO;
import com.redis.demo.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    // Create new product
    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        log.info("Received request to create product: {}", productDTO);
        ProductDTO createdProduct = productService.saveProduct(productDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    // Get all products
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        log.info("Received request to get all products");
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        log.info("Received request to get product by ID: {}", id);
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    // Update product (PUT - full update)
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {
        log.info("Received request to update product with ID: {}", id);
        ProductDTO updatedProduct = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    // Partial update product (PATCH)
//    @PatchMapping("/{id}")
//    public ResponseEntity<ProductDTO> partialUpdateProduct(
//            @PathVariable Long id,
//            @RequestBody ProductDTO productDTO) {
//        log.info("Received request to partially update product with ID: {}", id);
//        ProductDTO updatedProduct = productService.partialUpdateProduct(id, productDTO);
//        return ResponseEntity.ok(updatedProduct);
//    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("Received request to delete product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // Search products by name
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProductsByName(@RequestParam String name) {
        log.info("Received request to search products by name: {}", name);
        List<ProductDTO> products = productService.searchProductsByName(name);
        return ResponseEntity.ok(products);
    }

    // Get products by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable String category) {
        log.info("Received request to get products by category: {}", category);
        List<ProductDTO> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(products);
    }

    // Get products by price range
    @GetMapping("/price-range")
    public ResponseEntity<List<ProductDTO>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        log.info("Received request to get products by price range: {} to {}", minPrice, maxPrice);
        List<ProductDTO> products = productService.getProductsByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(products);
    }

    // Update product quantity
//    @PatchMapping("/{id}/quantity")
//    public ResponseEntity<ProductDTO> updateProductQuantity(
//            @PathVariable Long id,
//            @RequestBody Map<String, Integer> request) {
//        Integer quantity = request.get("quantity");
//        if (quantity == null) {
//            return ResponseEntity.badRequest().build();
//        }
//        log.info("Received request to update quantity for product ID: {} to {}", id, quantity);
//        ProductDTO updatedProduct = productService.updateProductQuantity(id, quantity);
//        return ResponseEntity.ok(updatedProduct);
//    }

    @PostMapping("/cache/warmup")
    public ResponseEntity<String> warmUpCache() {
        productService.warmUpCache();
        return ResponseEntity.ok("Cache warmed up successfully");
    }

    @PostMapping("/cache/clear")
    public ResponseEntity<String> clearProductCache() {
        productService.clearAllCache();
        return ResponseEntity.ok("Product cache cleared successfully");
    }

    @GetMapping("/cache/stats")
    public ResponseEntity<Map<String, Object>> getCacheStats() {
        Map<String, Object> stats = productService.getCacheStats();
        return ResponseEntity.ok(stats);
    }
}
