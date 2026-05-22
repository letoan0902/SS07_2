package org.example.ss07_2.service;

import org.example.ss07_2.model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();

    public Product addProduct(Product product) {
        products.add(product);
        System.out.println(">>> [ProductService] Đã thêm sản phẩm: " + product);
        return product;
    }

    public List<Product> getAll() {
        return products;
    }
}
