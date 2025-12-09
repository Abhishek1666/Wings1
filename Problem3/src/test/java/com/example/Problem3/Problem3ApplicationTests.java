package com.example.Problem3;

import org.json.JSONArray;
import org.json.JSONObject;

import org.junit.jupiter.api.*;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.CoreMatchers.equalTo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;


@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@AutoConfigureMockMvc
class Problem3ApplicationTests {

    private MockMvc mvc;

    private final String c_u = "jack", s_u = "apple", p = "pass_word";

    @Autowired
    WebApplicationContext context;

    @BeforeEach
    void setMockMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    @Order(4)
    public void productSearchStatus() throws Exception {
        mvc.perform(get("/api/public/product/search")
                        .param("keyword", "keyword"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", notNullValue()));
    }


    @Test
    @Order(5)
    public void productSearchWithoutKeyword() throws Exception {
        mvc.perform(get("/api/public/product/search"))
                .andExpect(status().is(400));
    }

    @Test
    @Order(6)
    public void productSearchWithProductName() throws Exception {
        MvcResult res = mvc.perform(get("/api/public/product/search").param("keyword", "tablet"))
                .andExpect(status().is(200))
                .andReturn();

        // Parse response as JSONArray
        JSONArray arr = new JSONArray(res.getResponse().getContentAsString());

        // Assert size of the array
        assert (arr.length() > 0);

        // Iterate through the JSONArray
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            assert (obj.getString("productName").toLowerCase().contains("tablet"));
        }
    }

    @Test
    @Order(7)
    public void productSearchWithCategoryName() throws Exception {
        MvcResult res = mvc.perform(get("/api/public/product/search").param("keyword", "medicine"))
                .andExpect(status().is(200))
                .andReturn();

        // Parse response as JSONArray
        JSONArray arr = new JSONArray(res.getResponse().getContentAsString());

        // Iterate through the JSONArray
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);

            // Assuming categoryName is inside a "category" object
            JSONObject categoryObj = obj.getJSONObject("category");
            String categoryName = categoryObj.getString("categoryName");

            // Now check if the categoryName contains "medicine"
            assert (categoryName.toLowerCase().contains("medicine"));
        }
    }

    @Test
    @Order(8)
    public void consumerLoginWithBadCreds() throws Exception {
        mvc.perform(post("/api/public/login").contentType(MediaType.APPLICATION_JSON)
                        .content(getJSONCreds(c_u, "password")))
                .andExpect(status().is(401));
    }

    @Test
    @Order(9)
    public void consumerLoginWithValidCreds() throws Exception {
        assertEquals(200, loginHelper(c_u, p).getStatus());
        assertNotEquals("", loginHelper(c_u, p).getContentAsString());
    }

    @Test
    @Order(10)
    public void consumerSetCartWithValidJWT() throws Exception {
        String responseContent = loginHelper(c_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        mvc.perform(get("/api/auth/consumer/cart")
                        .header("Authorization","Bearer " + jwtToken))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$.cartId", is(notNullValue())))
                .andExpect(jsonPath("$.cartProducts[0].quantity", is(notNullValue())))
                .andExpect(jsonPath("$.cartProducts[0].product.productName", containsStringIgnoringCase("Crocin pain relief tablet")))
                .andExpect(jsonPath("$.cartProducts[0].product.category.categoryName", is("Medicines")));
    }

    @Test
    @Order(11)
    public void sellerApiWithConsumerJWT() throws Exception {
        String responseContent = loginHelper(c_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        mvc.perform(get("/api/auth/seller/product")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
                .andExpect(status().is(403));
    }

    @Test
    @Order(12)
    public void sellerLoginWithValidCreds() throws Exception {
        assertEquals(200, loginHelper(s_u, p).getStatus());
        assertNotEquals("", loginHelper(s_u, p).getContentAsString());
    }

    @Test
    @Order(13)
    public void sellerGetProductsWithValidJWT() throws Exception {
        String responseContent = loginHelper(s_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        mvc.perform(get("/api/auth/seller/product")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$.[0].productId", is(notNullValue())))
                .andExpect(jsonPath("$.[0].productName", containsStringIgnoringCase("Apple iPad 10.2th Gen WiFi IOS Tablet")))
                .andExpect(jsonPath("$.[0].category.categoryName", is("Electronics")));
    }

    @Test
    @Order(14)
    public void consumerApiWithSellerJWT() throws Exception {
        String responseContent = loginHelper(s_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        mvc.perform(get("/api/auth/consumer/cart")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
                .andExpect(status().is(403));
    }

    static String createdURI;

    @Test
    @Order(15)
    public void sellerAddNewProduct() throws Exception {
        String responseContent = loginHelper(s_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        createdURI = mvc.perform(post("/api/auth/seller/product")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(getProduct(3, "iPhone 11", 49999.0, 2, "Electronics").toString()))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

    }

    @Test
    @Order(16)
    public void sellerCheckAddedNewProduct() throws Exception {
        String responseContent = loginHelper(s_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        mvc.perform(get(new URL(createdURI).getPath())
                        .header( "Authorization", "Bearer " + jwtToken))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$.productId", is(3)))
                .andExpect(jsonPath("$.productName", is("iPhone 11")))
                .andExpect(jsonPath("$.category.categoryName", is("Electronics")));

        // Optional: Check if it's also in the general products list (assuming the API returns it now)
        mvc.perform(get("/api/auth/seller/product")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
                .andExpect(status().is(200))
                .andExpect(content().string(containsString("iPhone 11")));
    }


    /* --- Utility Methods --- */

    public String getJSONCreds(String u, String p) {
        Map<String, String> map = new HashMap<>();
        map.put("username", u);
        map.put("password", p);
        return new JSONObject(map).toString();
    }

    public MockHttpServletResponse loginHelper(String u, String p) throws Exception {
        return mvc.perform(post("/api/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(getJSONCreds(u, p)))
                .andReturn().getResponse();
    }

    public JSONObject getProduct(int id, String name, Double price, int cId, String cName) {
        Map<String, Object> categoryMap = new HashMap<>();
        categoryMap.put("categoryId", String.valueOf(cId));
        categoryMap.put("categoryName", cName);

        Map<String, Object> map = new HashMap<>();
        map.put("productId", id);
        map.put("productName", name);
        map.put("price", String.valueOf(price));
        map.put("category", categoryMap);

        return new JSONObject(map);
    }



    // ... Code from previous requests (up to Order 16) ...



    @Test
    @Order(17)
    public void sellerCheckProductFromAnotherSeller() throws Exception {
        String responseContent = loginHelper("glaxo", p).getContentAsString(); // Note: Assumes a "glaxo" user for this test

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        mvc.perform(get(new URL(createdURI).getPath())
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().is(404));

        mvc.perform(get("/api/auth/seller/product")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
                .andExpect(status().is(200))
                .andExpect(content().string(not(containsString("iPhone 11"))));
    }

    @Test
    @Order(18)
    public void sellerUpdateProduct() throws Exception {
        String responseContent = loginHelper(s_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        String[] arr = createdURI.split("/");

        // Update the product (iPhone 11 to iPhone 12, new price)
        mvc.perform(put("/api/auth/seller/product")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(getProduct(Integer.parseInt(arr[arr.length - 1]), "iPhone 12", 98999.0, 2, "Electronics").toString())
                        )
                .andExpect(status().is(200));

        // Check if the product was updated
        mvc.perform(get(new URL(createdURI).getPath())
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$.productId", is(Integer.valueOf(arr[arr.length - 1]))))
                .andExpect(jsonPath("$.productName", is("iPhone 12")))
                .andExpect(jsonPath("$.category.categoryName", is("Electronics")));

        // Check if the old product name is gone from the list
        mvc.perform(get("/api/auth/seller/product")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
                .andExpect(status().is(200))
                .andExpect(content().string(containsString("iPhone 12")));
    }

    @Test
    @Order(19)
    public void sellerUpdateProductWithWrongProductId() throws Exception {
        String responseContent = loginHelper(s_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        mvc.perform(put("/api/auth/seller/product")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(getProduct(30, "iPhone 12", 98999.0, 2, "Electronics").toString())) // Product ID 30 likely doesn't exist/belong to this seller
                .andExpect(status().is(404));
    }

    @Test
    @Order(20)
    public void consumerAddToCart() throws Exception {

        String responseContent = loginHelper(c_u, p).getContentAsString();
        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        String[] arr = createdURI.split("/");

        // GET cart (should NOT contain product)
        mvc.perform(get("/api/auth/consumer/cart")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(content().string(not(containsString("iPhone 12"))));

        // POST add product to cart
        mvc.perform(post("/api/auth/consumer/cart")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(

                                        getProduct(
                                                Integer.parseInt(arr[arr.length - 1]),
                                                "iPhone 12",
                                                98999.0,
                                                2,
                                                "Electronics").toString()

                        ))
                .andExpect(status().is(200));

        // GET again -> MUST contain product
        mvc.perform(get("/api/auth/consumer/cart")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(content().string(containsString("iPhone 12")));
    }

    @Test
    @Order(21)
    public void consumerAddProductToCartAgain() throws Exception {
        String responseContent = loginHelper(c_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        String[] arr = createdURI.split("/");

        // Attempt to add the same product (iPhone 12) to the cart again
        mvc.perform(post("/api/auth/consumer/cart")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(getCartProduct(getProduct(Integer.parseInt(arr[arr.length - 1]), "iPhone 12", 98999.0, 2, "Electronics"), 1).toString())) // quantity 1
                .andExpect(status().is(400)); // Expecting a Bad Request because it's already in the cart and should be updated via PUT
    }

    @Test
    @Order(22)
    public void consumerUpdateProductInCart() throws Exception {
        String responseContent = loginHelper(c_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        String[] arr = createdURI.split("/");

        // Update the product quantity in the cart (to quantity 2, for example)
        mvc.perform(put("/api/auth/consumer/cart")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(getCartProduct(getProduct(Integer.parseInt(arr[arr.length - 1]), "iPhone 12", 98999.0, 2, "Electronics"), 2).toString())) // quantity 2
                .andExpect(status().is(200));

        // Verify the cart contents and new quantity (assuming cartProducts[1] is the new item)
        mvc.perform(get("/api/auth/consumer/cart")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$.cartId", is(notNullValue())))
                .andExpect(jsonPath("$.cartProducts[1].quantity", is(2))) // Expecting the updated quantity of the iPhone 12
                .andExpect(jsonPath("$.cartProducts[1].product.productName", containsStringIgnoringCase("iPhone 12")))
                .andExpect(jsonPath("$.cartProducts[1].product.category.categoryName", is("Electronics")));
    }

    @Test
    @Order(23)
    public void consumerUpdateProductInCartWithZeroQuantity() throws Exception {
        String responseContent = loginHelper(c_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        String[] arr = createdURI.split("/");

        // Update the product quantity to 0 (which should remove it from the cart)
        mvc.perform(put("/api/auth/consumer/cart")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(getCartProduct(getProduct(Integer.parseInt(arr[arr.length - 1]), "iPhone 12", 98999.0, 2, "Electronics"), 0).toString())) // quantity 0
                .andExpect(status().is(200));

        // Verify the item is removed (check if cartProducts array size changes or if old item is gone)
        mvc.perform(get("/api/auth/consumer/cart")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
                .andExpect(status().is(200))
                .andExpect(jsonPath("$.cartId", is(notNullValue())))
                .andExpect(jsonPath("$.cartProducts", hasSize(1))) // Assumes only one other item ("Crocin") was left
                .andExpect(jsonPath("$.cartProducts[0].product.productName", containsStringIgnoringCase("Crocin pain relief tablet")))
                .andExpect(jsonPath("$.cartProducts[0].product.category.categoryName", is("Medicines")));
    }


    /* --- New Utility Method Extracted from Image 041fcb60-a8aa-4338-be10-af5b25a37767 --- */

    public JSONObject getCartProduct(JSONObject product, int q) {
        Map<String, Object> map = new HashMap<>();
        map.put("product", product);
        map.put("quantity", q);
        return new JSONObject(map);
    }

// ... Rest of the original utility methods (getJSONCreds, loginHelper, getProduct, createdURI) ...
}