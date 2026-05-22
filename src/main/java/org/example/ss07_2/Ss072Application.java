package org.example.ss07_2;

import org.example.ss07_2.exception.AccessDeniedException;
import org.example.ss07_2.model.Product;
import org.example.ss07_2.service.ProductService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Ss072Application {

    public static void main(String[] args) {
        SpringApplication.run(Ss072Application.class, args);
    }

    @Bean
    public CommandLineRunner demo(ProductService productService) {
        return args -> {
            System.out.println("\n========== DEMO: VIP cố gắng addProduct ==========");
            try {
                productService.addProduct(new Product(1L, "iPhone 15", 25000000));
            } catch (AccessDeniedException ex) {
                System.out.println("[CAUGHT] " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            }

            System.out.println("\n========== Danh sách sản phẩm sau khi VIP gọi addProduct ==========");
            System.out.println(productService.getAll());
            System.out.println("==> Sản phẩm KHÔNG được thêm vì exception đã chặn luồng.\n");
        };
    }
}
