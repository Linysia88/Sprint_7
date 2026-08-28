import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class OrderCreationTest {

    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = TestData.BASE_URL;
    }

    @ParameterizedTest
    @MethodSource("getColors")
    void orderCanBeCreatedWithDifferentColors(String[] colors) {

        Response response = createOrder(colors);

        checkStatusCode(response);
        checkTrack(response);
    }

    private static Stream<Arguments> getColors() {
        return Stream.of(
                Arguments.of((Object) new String[]{"BLACK"}),
                Arguments.of((Object) new String[]{"GREY"}),
                Arguments.of((Object) new String[]{"BLACK", "GREY"}),
                Arguments.of((Object) null)
        );
    }

    @Step("Создать заказ с указанными цветами")
    private Response createOrder(String[] colors) {

        Map<String, Object> order = new HashMap<>();

        order.put("firstName", TestData.ORDER_FIRST_NAME);
        order.put("lastName", TestData.ORDER_LAST_NAME);
        order.put("address", TestData.ORDER_ADDRESS);
        order.put("metroStation", TestData.ORDER_METRO_STATION);
        order.put("phone", TestData.ORDER_PHONE);
        order.put("rentTime", TestData.ORDER_RENT_TIME);
        order.put("deliveryDate", TestData.ORDER_DELIVERY_DATE);
        order.put("comment", TestData.ORDER_COMMENT);

        if (colors != null) {
            order.put("color", colors);
        }

        return given()
                .header("Content-Type", "application/json")
                .body(order)
                .post("/api/v1/orders");
    }

    @Step("Проверить код ответа: 201")
    private void checkStatusCode(Response response) {
        response.then()
                .statusCode(201);
    }

    @Step("Проверить наличие track в ответе")
    private void checkTrack(Response response) {
        response.then()
                .body("track", notNullValue());
    }
}