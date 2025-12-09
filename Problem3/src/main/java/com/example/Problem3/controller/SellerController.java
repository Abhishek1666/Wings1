package com.example.Problem3.controller;


import com.example.Problem3.config.UserinfoUserDetails;
import com.example.Problem3.models.Category;
import com.example.Problem3.models.Product;
import com.example.Problem3.models.UserInfo;
import com.example.Problem3.repository.CategoryRepo;
import com.example.Problem3.repository.ProductRepo;
import com.example.Problem3.repository.UserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;

@RestController
@RequestMapping("/api/auth/seller")
public class SellerController {

    @Autowired
    ProductRepo productRepo;

    @Autowired
    UserInfoRepository userRepo;

    @Autowired
    CategoryRepo categoryRepo;

    @PostMapping("/product")
    public ResponseEntity<Object> postProduct(Principal principal, @RequestBody  Product product) {
        UserinfoUserDetails userDetails = (UserinfoUserDetails) ((Authentication) principal).getPrincipal();
        Category category = categoryRepo.findByCategoryName(product.getCategory().getCategoryName()).get();
        Product p2 = new Product();
        p2.setProductId(product.getProductId());
        p2.setSeller(userDetails.getUserInfo());
        p2.setProductName(product.getProductName());
        p2.setCategory(category);
        p2.setPrice(product.getPrice());
        productRepo.saveAndFlush(p2);
        URI location = URI.create("http://localhost:8000/api/auth/seller/product/" + p2.getProductId());
        return ResponseEntity.created(location).body(p2);
    }

    @GetMapping("/product")
    public ResponseEntity<Object> getAllProduct(Principal principal) {
        UserinfoUserDetails userDetails = (UserinfoUserDetails) ((Authentication) principal).getPrincipal();
       return ResponseEntity.ok(productRepo.findBySeller_UserId(userDetails.getUserInfo().getUserId()));

    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<Object> getProduct(Principal principal, @PathVariable Integer productId) {
        UserinfoUserDetails userDetails = (UserinfoUserDetails) ((Authentication) principal).getPrincipal();
        return ResponseEntity.ok(productRepo.findById(productId));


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
