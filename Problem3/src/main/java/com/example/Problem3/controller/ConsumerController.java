package com.example.Problem3.controller;

import com.example.Problem3.models.CartProduct;
import com.example.Problem3.models.Product;
import com.example.Problem3.repository.CartProductRepo;
import com.example.Problem3.repository.CartRepo;
import com.example.Problem3.repository.ProductRepo;
import com.example.Problem3.repository.UserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth/consumer")
public class ConsumerController {

    @Autowired
    ProductRepo productRepo;

    @Autowired
    CartRepo cartRepo;

    @Autowired
    CartProductRepo cpRepo;

    @Autowired
    UserInfoRepository userRepo;

    @GetMapping("/cart")
    public ResponseEntity<Object> getCart(Principal principal) {

        System.out.println("Logged in as: " + principal.getName());

        return ResponseEntity.ok(cartRepo.findByUserInfoUsername(principal.getName()).get());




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
