package com.ecommerce.service;

import com.ecommerce.dto.request.ProductRequest;
import com.ecommerce.entity.Product;

import java.util.List;

public interface ProductService {

    Product create(ProductRequest request);

    Product update(Long id, ProductRequest request);

    Product getById(Long id);

    List<Product> getAll();

    void delete(Long id);
}