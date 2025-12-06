package com.example.Problem3.models;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class Product {

    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Id
    @JsonIgnore
    private int productId;

    private String productName;

    private  double price;


    @ManyToOne
    @JoinColumn(name="seller_id",referencedColumnName = "userId",updatable = false)
    @JsonIgnore
    private UserInfo seller;


    @ManyToOne
    @JoinColumn(name="category_id", referencedColumnName = "categoryId", updatable = false)
    @JsonIgnore
    private Category category;

    public Product() {
        super();
    }


    public Product(double price, String productName, UserInfo seller, Category category) {
        this.price = price;
        this.productName = productName;
        this.seller = seller;
        this.category = category;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public UserInfo getSeller() {
        return seller;
    }

    public void setSeller(UserInfo seller) {
        this.seller = seller;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", price=" + price +
                ", seller=" + seller +
                ", category=" + category +
                '}';
    }
}
