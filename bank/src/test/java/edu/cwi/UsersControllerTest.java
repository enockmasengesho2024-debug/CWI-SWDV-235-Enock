package edu.cwi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;

class UsersControllerTests {

    private static final String ADMIN_COOKIE =
            "javalin-cookie-store="
            + "eyJ1c2VyLWlkIjoxLCJ1c2VyLXJvbGUiOiJBRE1JTiJ9";

    Javalin app;

    @BeforeEach
    void createApp() {
        app = Main.createApp();
    }

    @Test
    void get_admin_returns_200() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/users/1",
                    request -> request.header("Cookie", ADMIN_COOKIE));

            String jsonBody = response.body().string();
            assertEquals(200, response.code(), jsonBody);

            ObjectMapper mapper = new ObjectMapper();
            User user = mapper.readValue(jsonBody, User.class);

            assertNotNull(user);
            assertEquals(1L, user.getId().longValue());
            assertEquals("admin", user.getUsername());
            assertEquals("ADMIN", user.getRole());
            assertFalse(mapper.readTree(jsonBody).has("password"));
        });
    }

    @Test
    void get_users_without_cookie_returns_401() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/users");

            assertEquals(
                    401,
                    response.code(),
                    response.body().string()
            );
        });
    }
}