package org.example.productsservice.web;

import org.example.productsservice.entities.Product;
import org.example.productsservice.repository.ProductRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin("*")
public class ProductRestAPI {

    private ProductRepository productRepository;

    public ProductRestAPI(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/products")
    public List<Product> listProducts() {
        return productRepository.findAll();
    }

    @GetMapping("/products/{id}")
    public Product findById(@PathVariable("id") Long id) {
        return productRepository.findById(id).orElseThrow();
    }

    @DeleteMapping("/products/{id}")
    public void deleteById(@PathVariable("id") Long id) {
        productRepository.deleteById(id);
    }
}