package com.website.lider.technologies.service;

import com.website.lider.technologies.entity.Product;
import com.website.lider.technologies.exception.BusinessException;
import com.website.lider.technologies.exception.ResourceNotFoundException;
import com.website.lider.technologies.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {
  private final ProductRepository productRepository;

  private void validateName(String name) {
    if (name == null || name.isBlank() || name.trim().length() > 100)
      throw new BusinessException("Product name is required and must be at most 100 characters");
  }

  public Product createProduct(Product input) {
    validateName(input.getName());
    if (input.getCode() == null || !input.getCode().matches("[A-Za-z0-9_-]{1,50}"))
      throw new BusinessException(
          "Product code must contain 1–50 letters, numbers, hyphens or underscores");
    if (productRepository.existsByCode(input.getCode()))
      throw new BusinessException("Product code already exists");
    Product product = new Product();
    product.setName(input.getName().trim());
    product.setCode(input.getCode());
    product.setDescription(input.getDescription());
    product.setIsActive(true);
    return productRepository.save(product);
  }

  @Transactional(readOnly = true)
  public Product getProductById(Long id) {
    return productRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
  }

  @Transactional(readOnly = true)
  public List<Product> getAllActiveProducts() {
    return productRepository.findByIsActiveTrue();
  }

  @Transactional(readOnly = true)
  public List<Product> getAllProducts() {
    return productRepository.findAll();
  }

  public Product updateProduct(Long id, Product input) {
    validateName(input.getName());
    Product product = getProductById(id);
    product.setName(input.getName().trim());
    product.setDescription(input.getDescription());
    if (input.getIsActive() != null) product.setIsActive(input.getIsActive());
    return productRepository.save(product);
  }

  public void deactivateProduct(Long id) {
    Product product = getProductById(id);
    product.setIsActive(false);
    productRepository.save(product);
  }
}
