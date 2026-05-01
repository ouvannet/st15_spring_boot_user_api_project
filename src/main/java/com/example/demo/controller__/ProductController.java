package com.example.demo.controller__;

import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import com.example.demo.service.ProductService;
import com.example.demo.entity.Product;
import com.example.demo.dto.ProductRequest;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // Add one product
    @PostMapping
    public Product addProduct(@Valid @RequestBody ProductRequest request) {
        Product product = mapToEntity(request);
        return service.addProduct(product);
    }

    // Add multiple products
    @PostMapping("/bulk")
    public List<Product> addProducts(@Valid @RequestBody List<ProductRequest> requests) {
        List<Product> products = requests.stream().map(this::mapToEntity).toList();
        return service.addProducts(products);
    }

    // Delete by id
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable Long id) {
        service.deleteProduct(id);
        return "Product deleted successfully!";
    }

    // Update by id
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Product product = mapToEntity(request);
        return service.updateProduct(id, product);
    }

    // Get by id
    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        return service.getProduct(id);
    }

    // Get all
    @GetMapping
    public List<Product> getAllProducts() {
        return service.getAllProducts();
    }

    // Mapping helper
    private Product mapToEntity(ProductRequest req) {
        Product p = new Product();
        p.setNameKh(req.getNameKh());
        p.setNameEn(req.getNameEn());
        p.setPrice(req.getPrice());
        p.setIsActive(req.getIsActive());
        p.setCreatedDate(req.getCreatedDate());
        return p;
    }
}
