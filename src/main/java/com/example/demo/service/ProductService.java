package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository repository;

    public Product addProduct(Product product) {
        return repository.save(product);
    }

    public List<Product> addProducts(List<Product> products) {
        return repository.saveAll(products);
    }

    public void deleteProduct(Long id) {
        repository.deleteById(id);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        return repository.findById(id).map(product -> {
            product.setNameKh(updatedProduct.getNameKh());
            product.setNameEn(updatedProduct.getNameEn());
            product.setPrice(updatedProduct.getPrice());
            product.setIsActive(updatedProduct.getIsActive());
            product.setCreatedDate(updatedProduct.getCreatedDate());
            return repository.save(product);
    }).orElseThrow(() -> new com.example.demo.exception.NotFoundException("Product not found with id " + id));
    }

    public Product getProduct(Long id) {
    return repository.findById(id).orElseThrow(() -> new com.example.demo.exception.NotFoundException("Product not found with id " + id));
    }

    public List<Product> getAllProducts() {
        return repository.findAll();
    }
}
