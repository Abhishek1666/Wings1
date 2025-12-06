package com.example.Problem3.controller;

import com.example.Problem3.models.CartProduct;
import com.example.Problem3.models.Product;
import com.example.Problem3.repository.CartProductRepo;
import com.example.Problem3.repository.CartRepo;
import com.example.Problem3.repository.ProductRepo;
import com.example.Problem3.repository.UserInfoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth/consumer")
public class ConsumerController {

    ProductRepo productRepo;

    CartRepo cartRepo;

    CartProductRepo cpRepo;

    UserInfoRepository userRepo;

    @GetMapping("/cart")
    public ResponseEntity<Object> getCart(Principal principal) {
        return null;
    }

    @PostMapping("/cart")
    public ResponseEntity<Object> postCart(Principal principal, Product product) {
        return null;
    }

    @PutMapping("/cart")
    public ResponseEntity<Object> putCart(Principal principal, CartProduct cp) {
        return null;
    }


    @DeleteMapping("/cart")
    public ResponseEntity<Object> deleteCart(Principal principal, Product product) {
        return null;
    }


}
