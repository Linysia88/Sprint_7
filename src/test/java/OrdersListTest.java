import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class OrdersListTest {

    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = TestData.BASE_URL;
    }

    @Test
    void ordersListIsReturned() {
        Response response = getOrders();

        checkStatusCode(response);
        checkOrdersList(response);
    }

    @Step("Получить список заказов")
    private Response getOrders() {
        return given()
                .get("/api/v1/orders");
    }

    @Step("Проверить код ответа: 200")
    private void checkStatusCode(Response response) {
        response.then()
                .statusCode(200);
    }

    @Step("Проверить, что список заказов присутствует в ответе")
    private void checkOrdersList(Response response) {
        response.then()
                .body("orders", notNullValue());
    }
}