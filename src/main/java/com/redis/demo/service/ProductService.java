package com.redis.demo.service;

import com.redis.demo.dto.ProductDTO;
import com.redis.demo.entity.Product;
import com.redis.demo.exception.ResourceNotFoundException;
import com.redis.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final RedisService redisService;

    private static final String PRODUCT_CACHE_PREFIX = "product:";
    private static final String PRODUCT_LIST_CACHE_KEY = "products:all";
    private static final String PRODUCT_COUNT_CACHE_KEY = "products:count";

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        BeanUtils.copyProperties(product, dto);
        return dto;
    }

    private Product convertToEntity(ProductDTO dto) {
        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        return product;
    }

    // Cache product by ID
    @Cacheable(value = "products", key = "'product:' + #id")
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        log.info("Fetching product with ID: {} from database", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id.toString()));
        return convertToDTO(product);
    }

    // Cache all products
    @Cacheable(value = "productList", key = "'all'")
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        log.info("Fetching all products from database");
        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Save product and clear list cache
    @Caching(
            evict = {
                    @CacheEvict(value = "productList", allEntries = true),
                    @CacheEvict(value = "products", key = "'products:count'")
            }
    )
    public ProductDTO saveProduct(ProductDTO productDTO) {
        log.info("Saving new product: {}", productDTO.getName());
        Product product = convertToEntity(productDTO);
        Product savedProduct = productRepository.save(product);

        // Manual caching for immediate access
        ProductDTO savedDTO = convertToDTO(savedProduct);
        String cacheKey = PRODUCT_CACHE_PREFIX + savedDTO.getId();
        redisService.setValueWithTTL(cacheKey, savedDTO, 10, TimeUnit.MINUTES);

        return savedDTO;
    }

    // Update product and update cache
    @Caching(
            put = @CachePut(value = "products", key = "'product:' + #id"),
            evict = {
                    @CacheEvict(value = "productList", allEntries = true),
                    @CacheEvict(value = "products", key = "'products:count'")
            }
    )
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        log.info("Updating product with ID: {}", id);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id.toString()));

        existingProduct.setName(productDTO.getName());
        existingProduct.setDescription(productDTO.getDescription());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setCategory(productDTO.getCategory());
        existingProduct.setQuantity(productDTO.getQuantity());

        Product updatedProduct = productRepository.save(existingProduct);
        return convertToDTO(updatedProduct);
    }

    // Delete product and clear cache
    @Caching(
            evict = {
                    @CacheEvict(value = "products", key = "'product:' + #id"),
                    @CacheEvict(value = "productList", allEntries = true),
                    @CacheEvict(value = "products", key = "'products:count'")
            }
    )
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", "id", id.toString());
        }
        productRepository.deleteById(id);

        // Manual cache cleanup
        redisService.clearProductCache(id);
    }

    // Cache with custom TTL using RedisService
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(String category) {
        String cacheKey = "products:category:" + category;

        // Try to get from cache first
        Object cached = redisService.getValue(cacheKey);
        if (cached != null) {
            log.info("Cache hit for category: {}", category);
            return (List<ProductDTO>) cached;
        }

        log.info("Cache miss for category: {}. Fetching from database", category);
        List<ProductDTO> products = productRepository.findByCategory(category)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // Store in cache with custom TTL
        redisService.setValueWithTTL(cacheKey, products, 5, TimeUnit.MINUTES);

        return products;
    }

    // Manual caching example
    @Transactional(readOnly = true)
    public List<ProductDTO> searchProductsByName(String keyword) {
        String cacheKey = "products:search:" + keyword.toLowerCase();

        // Check cache
        Object cached = redisService.getValue(cacheKey);
        if (cached != null) {
            log.debug("Cache hit for search: {}", keyword);
            return (List<ProductDTO>) cached;
        }

        log.debug("Cache miss for search: {}. Fetching from database", keyword);
        List<ProductDTO> products = productRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // Cache with short TTL for search results
        redisService.setValueWithTTL(cacheKey, products, 2, TimeUnit.MINUTES);

        return products;
    }

    // Get total product count with caching
    @Cacheable(value = "products", key = "'products:count'")
    @Transactional(readOnly = true)
    public Long getTotalProductCount() {
        log.info("Fetching total product count from database");
        return productRepository.count();
    }

    // Get products by price range with caching
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        String cacheKey = String.format("products:price:%.2f-%.2f", minPrice, maxPrice);

        Object cached = redisService.getValue(cacheKey);
        if (cached != null) {
            log.debug("Cache hit for price range: {} to {}", minPrice, maxPrice);
            return (List<ProductDTO>) cached;
        }

        log.debug("Cache miss for price range: {} to {}. Fetching from database", minPrice, maxPrice);
        List<ProductDTO> products = productRepository.findByPriceBetween(minPrice, maxPrice)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        redisService.setValueWithTTL(cacheKey, products, 5, TimeUnit.MINUTES);

        return products;
    }

    // Clear all cache manually
    public void clearAllCache() {
        redisService.clearAllCache();
        log.info("All cache cleared");
    }

    // Manual cache warming
    public void warmUpCache() {
        log.info("Warming up cache...");
        List<ProductDTO> products = getAllProducts(); // This will cache all products
        products.forEach(product -> {
            String cacheKey = PRODUCT_CACHE_PREFIX + product.getId();
            redisService.setValueWithTTL(cacheKey, product, 30, TimeUnit.MINUTES);
        });
        log.info("Cache warmed up with {} products", products.size());
    }

    // Get cache statistics
    public Map<String, Object> getCacheStats() {
        String allCacheKey = "products:all";
        String countKey = "products:count";

        boolean allCached = redisService.hasKey(allCacheKey);
        boolean countCached = redisService.hasKey(countKey);
        Long allExpire = redisService.getExpire(allCacheKey, TimeUnit.SECONDS);
        Long countExpire = redisService.getExpire(countKey, TimeUnit.SECONDS);

        return Map.of(
                "allProductsCached", allCached,
                "countCached", countCached,
                "allProductsTTL", allExpire != null ? allExpire : -1,
                "countTTL", countExpire != null ? countExpire : -1,
                "totalProducts", getTotalProductCount()
        );
    }
}