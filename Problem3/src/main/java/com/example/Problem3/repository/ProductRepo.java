package com.example.Problem3.repository;


import com.example.Problem3.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepo extends JpaRepository<Product,Integer> {

    List<Product> findByProductNameContainingIgnoreCaseOrCategoryCategoryNameContainingIgnoreCase(String productName, String categoryName);
    List<Product> findBySeller_UserId(int userId);

    Optional<Product> findBySeller_UserIdAndProductId(int userId, int productId);

}
