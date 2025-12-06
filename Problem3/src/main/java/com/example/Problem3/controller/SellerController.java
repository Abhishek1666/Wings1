package com.example.Problem3.controller;


import com.example.Problem3.models.Product;
import com.example.Problem3.repository.CategoryRepo;
import com.example.Problem3.repository.ProductRepo;
import com.example.Problem3.repository.UserInfoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RequestMapping("/api/auth/seller")
public class SellerController {

    ProductRepo productRepo;

    UserInfoRepository userRepo;

    CategoryRepo categoryRepo;

    @PostMapping("/product")
    public ResponseEntity<Object> postProduct(Principal principal, Product product) {
        //get user from principal
        //get category from product
        //save product
        //save cart product
        return null;
    }

    @GetMapping("/product")
    public ResponseEntity<Object> getAllProduct(Principal principal) {
        //get user from principal
        //get product from user
        return null;
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<Object> getProduct(Principal principal, Integer productId) {
        //get user from principal
        //get product from user
        return null;
    }

    @PutMapping("/product")
    public ResponseEntity<Object> putProduct(Principal principal, Product updatedProduct){
        //get user from principal
        //get product from user
        //update product
        return null;
    }

    @DeleteMapping("/product")
    public ResponseEntity<Object> deleteProduct(Principal principal, Integer productId){
        //get user from principal
        //get product from user
        //delete product
        return null;
    }




}
