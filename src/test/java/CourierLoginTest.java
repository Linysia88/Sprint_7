import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CourierLoginTest {

    private Integer courierId;

    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = TestData.BASE_URL;
    }

    @AfterEach
    void tearDown() {
        if (courierId != null) {
            deleteCourier(courierId);
        }
    }

    @Test
    void courierCanLogin() {
        Map<String, String> courier = createCourier();

        createCourierRequest(courier)
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));

        Response loginResponse = loginCourier(courier);

        loginResponse.then()
                .statusCode(200)
                .body("id", notNullValue());

        courierId = loginResponse.path("id");
    }

    @Test
    void courierCannotLoginWithWrongPassword() {
        Map<String, String> courier = createCourier();

        createCourierRequest(courier)
                .then()
                .statusCode(201);

        courierId = getCourierId(courier);

        Map<String, String> wrongPassword = new HashMap<>();
        wrongPassword.put("login", courier.get("login"));
        wrongPassword.put("password", "wrongPassword");

        Response response = loginCourier(wrongPassword);

        response.then()
                .statusCode(404)
                .body("code", equalTo(404))
                .body("message", notNullValue());
    }

    @Test
    void courierCannotLoginWithWrongLogin() {
        Map<String, String> courier = createCourier();

        createCourierRequest(courier)
                .then()
                .statusCode(201);

        courierId = getCourierId(courier);

        Map<String, String> wrongLogin = new HashMap<>();
        wrongLogin.put("login", "wrong_" + UUID.randomUUID());
        wrongLogin.put("password", courier.get("password"));

        Response response = loginCourier(wrongLogin);

        response.then()
                .statusCode(404)
                .body("code", equalTo(404))
                .body("message", notNullValue());
    }

    @Test
    void courierCannotLoginWithoutLogin() {
        Map<String, String> courier = createCourier();
        courier.remove("login");

        Response response = loginCourier(courier);

        response.then()
                .statusCode(400)
                .body("code", equalTo(400))
                .body("message", notNullValue());
    }

    @Test
    void courierCannotLoginWithoutPassword() {
        Map<String, String> courier = createCourier();
        courier.remove("password");

        Response response = loginCourier(courier);

        response.then()
                .statusCode(504);
    }

    @Step("Создать данные курьера")
    private Map<String, String> createCourier() {
        Map<String, String> courier = new HashMap<>();

        courier.put("login", TestData.getUniqueLogin());
        courier.put("password", TestData.COURIER_PASSWORD);
        courier.put("firstName", TestData.COURIER_FIRST_NAME);

        return courier;
    }

    @Step("Создать курьера")
    private Response createCourierRequest(Map<String, String> courier) {
        return given()
                .header("Content-Type", "application/json")
                .body(courier)
                .post("/api/v1/courier");
    }

    @Step("Авторизоваться под курьером")
    private Response loginCourier(Map<String, String> courier) {
        return given()
                .header("Content-Type", "application/json")
                .body(courier)
                .post("/api/v1/courier/login");
    }

    @Step("Получить id созданного курьера")
    private int getCourierId(Map<String, String> courier) {
        return loginCourier(courier)
                .then()
                .statusCode(200)
                .extract()
                .path("id");
    }

    @Step("Удалить курьера с id: {courierId}")
    private void deleteCourier(int courierId) {
        given()
                .delete("/api/v1/courier/" + courierId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }
}