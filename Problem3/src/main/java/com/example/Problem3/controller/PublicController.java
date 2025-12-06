package com.example.Problem3.controller;


import com.example.Problem3.models.Product;
import com.example.Problem3.repository.ProductRepo;
import com.example.Problem3.repository.UserInfoRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RequestMapping("/api/public")
public class PublicController {

    ProductRepo productRepo;

    UserInfoRepository userRepo;

    private AuthenticationManager authenticationManager;

    @GetMapping("product/search")
    public List<Product> getProducts(@RequestParam String keyword){
        return null;
    }

}
