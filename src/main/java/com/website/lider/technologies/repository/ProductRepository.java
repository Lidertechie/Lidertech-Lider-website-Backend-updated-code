package com.website.lider.technologies.repository;

import com.website.lider.technologies.entity.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

  Optional<Product> findByCode(String code);

  boolean existsByCode(String code);

  boolean existsByName(String name);

  List<Product> findByIsActiveTrue();
}
