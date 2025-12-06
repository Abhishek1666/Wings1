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

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.CoreMatchers.equalTo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.setup.SecurityMockMvcConfigurers.securitySetup;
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
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(securitySetup()).build();
    }

    @Test
    @Order(4)
    public void productSearchStatus() throws Exception {
        mvc.perform(get("/api/public/product/search").param("name", "keyword"))
                .andExpect(jsonPath("expression: $", is(notNullValue())));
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
        MvcResult res = mvc.perform(get("/api/public/product/search").param("name", "keyword"))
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
        MvcResult res = mvc.perform(get("/api/public/product/search").param("name", "keyword"))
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
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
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
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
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

    @Test
    @Order(15)
    public void sellerAddNewProduct() throws Exception {
        String responseContent = loginHelper(s_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        MvcResult result = mvc.perform(post("/api/auth/seller/product")
                        .header("name", "Authorization", "values", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(getProduct(3, "iPhone 11", 49999.0, 2, "Electronics")))
                .andExpect(status().is(201))
                .andReturn().getResponse().getRedirectedUrl();

        createdURI = result;
    }

    @Test
    @Order(16)
    public void sellerCheckAddedNewProduct() throws Exception {
        String responseContent = loginHelper(s_u, p).getContentAsString();

        JSONObject jsonResponse = new JSONObject(responseContent);
        String jwtToken = jsonResponse.getString("accessToken");

        mvc.perform(get(new URL(createdURI).getPath())
                        .header("name", "Authorization", "values", "Bearer " + jwtToken))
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

    public String getProduct(int id, String name, Double price, int cId, String cName) {
        Map<String, Object> categoryMap = new HashMap<>();
        categoryMap.put("categoryId", String.valueOf(cId));
        categoryMap.put("categoryName", cName);

        Map<String, Object> map = new HashMap<>();
        map.put("productId", id);
        map.put("productName", name);
        map.put("price", String.valueOf(price));
        map.put("category", categoryMap);

        return new JSONObject(map).toString();
    }

    static String createdURI;
}