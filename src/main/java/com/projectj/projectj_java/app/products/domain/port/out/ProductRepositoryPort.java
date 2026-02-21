package com.projectj.projectj_java.app.products.domain.port.out;

import com.projectj.projectj_java.app.products.domain.model.Product;
import java.util.List;

public interface ProductRepositoryPort {
    List<Product> findAll();
}
