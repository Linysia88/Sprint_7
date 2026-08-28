import java.util.UUID;

public class TestData {

    public static final String BASE_URL =
            "https://qa-scooter.education-services.ru";

    public static final String COURIER_PASSWORD = "123456";
    public static final String COURIER_FIRST_NAME = "Test";

    public static final String ORDER_FIRST_NAME = "Ксения";
    public static final String ORDER_LAST_NAME = "Ус";
    public static final String ORDER_ADDRESS = "Москва, ул. Петрова, д. 17/3";
    public static final int ORDER_METRO_STATION = 3;
    public static final String ORDER_PHONE = "+7 778 825-45-01";
    public static final int ORDER_RENT_TIME = 5;
    public static final String ORDER_DELIVERY_DATE = "2026-08-30";
    public static final String ORDER_COMMENT = "Тестовый заказ";

    public static String getUniqueLogin() {
        return "courier_" + UUID.randomUUID();
    }
}