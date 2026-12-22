package io.github.marcinandrzejczyk.toolshop.api;

import static io.restassured.RestAssured.given;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.marcinandrzejczyk.toolshop.config.TestConfig;
import io.github.marcinandrzejczyk.toolshop.data.TestUser;
import io.github.marcinandrzejczyk.toolshop.data.UserFactory;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.util.LinkedHashMap;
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

    private static String toJson(Object body) {
        try {
            return MAPPER.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize request body", e);
        }
    }
}
