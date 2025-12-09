package com.example.Problem3.dto;


import com.example.Problem3.models.*;
import com.example.Problem3.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader  implements CommandLineRunner {

    @Autowired
    private UserInfoRepository userRepo;

    @Autowired
    private CategoryRepo categoryRepo;

    @Autowired
    private CartRepo cartRepo;


    @Autowired
    private ProductRepo productRepo;


    @Autowired
    private CartProductRepo cartProductRepo;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        loadUserData();
        loadData();

    }

    private void loadUserData(){

        userRepo.save(new UserInfo("jack",passwordEncoder.encode("pass_word"),"CONSUMER"));
        userRepo.save(new UserInfo("bob", passwordEncoder.encode("pass_word"), "CONSUMER"));
        userRepo.save(new UserInfo("apple", passwordEncoder.encode("pass_word"), "SELLER"));
        userRepo.save(new UserInfo("glaxo", passwordEncoder.encode("pass_word"), "SELLER"));

        System.out.println("User Data got loaded in DB");
    }

    private void loadData(){

        categoryRepo.save(new com.example.Problem3.models.Category("Electronics"));
        categoryRepo.save(new com.example.Problem3.models.Category("Fashion"));
        categoryRepo.save(new com.example.Problem3.models.Category("Books"));
        categoryRepo.save(new com.example.Problem3.models.Category("Groceries"));
        categoryRepo.save(new com.example.Problem3.models.Category("Medicines"));


        System.out.println("Category Data got loaded in DB");

        UserInfo user3 = userRepo.findById(3).orElseThrow(() -> new RuntimeException("User not found"));
        UserInfo user4 = userRepo.findById(4).orElseThrow(() -> new RuntimeException("User not found"));

        Category cate1 = categoryRepo.findById(1).orElseThrow(() -> new RuntimeException("Category not found"));
        Category cate2 = categoryRepo.findById(5).orElseThrow(() -> new RuntimeException("Category not found"));

        Product product1 = new Product(29190, "Apple iPad 10.2th Gen WiFi IOS Tablet", user3, cate1);
        Product product2 = new Product(10, "Crocin pain relief tablet", user4, cate2);

        productRepo.save(product1);
        productRepo.save(product2);

        System.out.println("Product Data got loaded in DB");


        UserInfo user1 = userRepo.findById(1).orElseThrow(() -> new RuntimeException("User not found"));
        UserInfo user2 = userRepo.findById(2).orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart1 = new Cart(20,user1);
        Cart cart2 = new Cart(0.0, user2);

        cartRepo.save(cart1);
        cartRepo.save(cart2);
        System.out.println("Cart Data got loaded in DB");


        Product savedProduct1 = productRepo.findById(product1.getProductId()).orElseThrow(() -> new RuntimeException("Product not found"));
        Product savedProduct2 = productRepo.findById(product2.getProductId()).orElseThrow(() -> new RuntimeException("Product not found"));

        CartProduct cartProduct1 = new CartProduct(cart1, savedProduct2, 2);
        cartProductRepo.save(cartProduct1);
        System.out.println("CartProduct Data got loaded in DB");
    }
}
