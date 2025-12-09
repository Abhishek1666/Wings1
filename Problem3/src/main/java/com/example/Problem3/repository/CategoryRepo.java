package com.example.Problem3.repository;


import com.example.Problem3.models.Cart;
import com.example.Problem3.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepo extends JpaRepository<Category,Integer> {

    Optional<Category> findByCategoryName(String category);
}
