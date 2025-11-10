package com.example.ecomadmin.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductController(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public Page<Product> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "") String search) {

        if (search == null || search.isEmpty()) {
            return productRepository.findAll(PageRequest.of(page, size));
        } else {
            return productRepository.findByNameContainingIgnoreCase(search, PageRequest.of(page, size));
        }
    }

    @GetMapping("/{id}")
    public Product one(@PathVariable Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id " + id));
    }

    @PostMapping
    public Product create(@RequestBody Product p) {
        if (p.getCategory() != null && p.getCategory().getId() != null) {
            categoryRepository.findById(p.getCategory().getId()).ifPresent(p::setCategory);
        }
        return productRepository.save(p);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product p) {
        Product current = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id " + id));

        current.setName(p.getName());
        current.setDescription(p.getDescription());
        current.setPriceCents(p.getPriceCents());
        current.setCurrency(p.getCurrency());
        current.setSku(p.getSku());
        current.setInventory(p.getInventory());
        current.setActive(p.getActive());
        current.setImageUrl(p.getImageUrl());

        if (p.getCategory() != null && p.getCategory().getId() != null) {
            categoryRepository.findById(p.getCategory().getId()).ifPresent(current::setCategory);
        }

        return productRepository.save(current);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id " + id);
        }
        productRepository.deleteById(id);
    }
}
