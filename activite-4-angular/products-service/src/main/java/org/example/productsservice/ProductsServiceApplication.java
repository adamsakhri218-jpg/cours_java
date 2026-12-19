package org.example.productsservice;

import org.example.productsservice.entities.Product;
import org.example.productsservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProductsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductsServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner start(ProductRepository productRepository) {
        return args -> {

            productRepository.save(
                    new Product(null, "Computer", 5400, 10, false)
            );

            productRepository.save(
                    new Product(null, "Printer", 1299, 5, false)
            );

            productRepository.save(
                    new Product(null, "Smart Phone", 12000, 8, false)
            );
        };
    }
}