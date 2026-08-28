import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CourierCreationTest {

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
    void courierCanBeCreated() {
        Map<String, String> courier = createCourierData();

        Response response = createCourier(courier);

        checkStatusCode(response, 201);
        checkResponseBody(response);

        courierId = getCourierId(courier);
    }

    @Test
    void duplicateCourierCannotBeCreated() {
        Map<String, String> courier = createCourierData();

        Response firstResponse = createCourier(courier);

        checkStatusCode(firstResponse, 201);
        checkResponseBody(firstResponse);

        courierId = getCourierId(courier);

        Response duplicateResponse = createCourier(courier);

        checkStatusCode(duplicateResponse, 409);

        duplicateResponse.then()
                .body("code", equalTo(409))
                .body("message", notNullValue());
    }

    @Test
    void courierCannotBeCreatedWithoutLogin() {
        Map<String, String> courier = createCourierData();
        courier.remove("login");

        Response response = createCourier(courier);

        checkStatusCode(response, 400);

        response.then()
                .body("code", equalTo(400))
                .body("message", notNullValue());
    }

    @Test
    void courierCannotBeCreatedWithoutPassword() {
        Map<String, String> courier = createCourierData();
        courier.remove("password");

        Response response = createCourier(courier);

        checkStatusCode(response, 400);

        response.then()
                .body("code", equalTo(400))
                .body("message", notNullValue());
    }

    @Step("Создать уникальные данные курьера")
    private Map<String, String> createCourierData() {
        Map<String, String> courier = new HashMap<>();

        courier.put("login", TestData.getUniqueLogin());
        courier.put("password", TestData.COURIER_PASSWORD);
        courier.put("firstName", TestData.COURIER_FIRST_NAME);

        return courier;
    }

    @Step("Создать курьера")
    private Response createCourier(Map<String, String> courier) {
        return given()
                .header("Content-Type", "application/json")
                .body(courier)
                .post("/api/v1/courier");
    }

    @Step("Проверить код ответа: {expectedStatusCode}")
    private void checkStatusCode(Response response, int expectedStatusCode) {
        response.then()
                .statusCode(expectedStatusCode);
    }

    @Step("Проверить успешный ответ содержит ok: true")
    private void checkResponseBody(Response response) {
        response.then()
                .body("ok", equalTo(true));
    }

    @Step("Получить id созданного курьера")
    private int getCourierId(Map<String, String> courier) {
        return given()
                .header("Content-Type", "application/json")
                .body(courier)
                .post("/api/v1/courier/login")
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