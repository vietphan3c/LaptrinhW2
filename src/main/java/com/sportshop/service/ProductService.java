package com.sportshop.service;

import com.sportshop.model.Product;
import com.sportshop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    @Autowired private ProductRepository productRepository;

    public List<Product> findAll() { return productRepository.findAll(); }
    public List<Product> findByCategory(Long categoryId) { return productRepository.findByCategoryId(categoryId); }
    public List<Product> search(String keyword) { return productRepository.searchByName(keyword); }
    public List<Product> findLatest() { return productRepository.findTop8ByOrderByIdDesc(); }
    public Optional<Product> findById(Long id) { return productRepository.findById(id); }
    public Product save(Product product) { return productRepository.save(product); }
    public void delete(Long id) { productRepository.deleteById(id); }
}
