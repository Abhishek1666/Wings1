package com.example.Problem3.repository;

import com.example.Problem3.models.CartProduct;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface CartProductRepo extends JpaRepository<CartProduct, Long> {

    Optional<CartProduct> findByCartUserUserIdAndProductProductId(Integer userId,Integer prouctId);

    @Transactional
    void deleteByCartUserUserIdAndProductProductId(Integer userId, Integer productId);


}
