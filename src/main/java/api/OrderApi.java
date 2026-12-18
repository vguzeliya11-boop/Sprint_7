package api;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import model.OrderRequest;

import static io.restassured.RestAssured.given;

public class OrderApi {

    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String ORDERS_PATH = "/api/v1/orders";

    @Step("Создание нового заказа")
    public Response createOrder(OrderRequest order) {
        return given()
                .baseUri(BASE_URL)
                .filter(new AllureRestAssured())
                .header("Content-Type", "application/json")
                .body(order)
                .when()
                .post(ORDERS_PATH);
    }

    @Step("Получение списка заказов")
    public Response getOrderList() {
        return given()
                .baseUri(BASE_URL)
                .filter(new AllureRestAssured())
                .when()
                .get(ORDERS_PATH);
    }
}