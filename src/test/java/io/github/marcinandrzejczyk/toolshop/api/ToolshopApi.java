package io.github.marcinandrzejczyk.toolshop.api;

import static io.restassured.RestAssured.given;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.marcinandrzejczyk.toolshop.config.TestConfig;
import io.github.marcinandrzejczyk.toolshop.data.Product;
import io.github.marcinandrzejczyk.toolshop.data.TestUser;
import io.github.marcinandrzejczyk.toolshop.data.UserFactory;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ToolshopApi {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(TestConfig.apiUrl())
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .build();

    public TestUser registerNewUser() {
        TestUser user = UserFactory.newUser();
        register(user);
        return user;
    }

    public void register(TestUser user) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("first_name", user.firstName());
        body.put("last_name", user.lastName());
        body.put("dob", user.dateOfBirth().toString());
        body.put("email", user.email());
        body.put("password", user.password());

        given(spec)
                .body(toJson(body))
        .when()
                .post("/users/register")
        .then()
                .log().ifValidationFails()
                .statusCode(201);
    }

    public String login(TestUser user) {
        return given(spec)
                .body(toJson(Map.of("email", user.email(), "password", user.password())))
        .when()
                .post("/users/login")
        .then()
                .log().ifValidationFails()
                .statusCode(200)
                .extract().path("access_token");
    }

    public List<Product> inStockProducts(int count) {
        List<Product> products = productsOnFirstPage(true);
        if (products.size() < count) {
            throw new IllegalStateException(
                    "Expected at least " + count + " in-stock products, found " + products.size());
        }
        return products.subList(0, count);
    }

    public Product outOfStockProduct() {
        return productsOnFirstPage(false).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No out-of-stock product on the first page"));
    }

    private List<Product> productsOnFirstPage(boolean inStock) {
        String body = given(spec)
                .queryParam("page", 1)
        .when()
                .get("/products")
        .then()
                .log().ifValidationFails()
                .statusCode(200)
                .extract().asString();

        List<Product> products = new ArrayList<>();
        for (JsonNode product : readTree(body).path("data")) {
            if (product.path("in_stock").asBoolean() == inStock && !product.path("is_rental").asBoolean()) {
                products.add(new Product(product.path("id").asText(), product.path("name").asText()));
            }
        }
        return products;
    }

    private static String toJson(Object body) {
        try {
            return MAPPER.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize request body", e);
        }
    }

    private static JsonNode readTree(String json) {
        try {
            return MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not parse response body", e);
        }
    }
}
