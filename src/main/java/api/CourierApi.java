package api;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import model.CourierRequest;
import model.LoginRequest;

import static io.restassured.RestAssured.given;

public class CourierApi {

    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String COURIER_PATH = "/api/v1/courier";
    private static final String LOGIN_PATH = "/api/v1/courier/login";

    @Step("Создание нового курьера")
    public Response createCourier(CourierRequest courier) {
        return given()
                .baseUri(BASE_URL)
                .filter(new AllureRestAssured())
                .header("Content-Type", "application/json")
                .body(courier)
                .when()
                .post(COURIER_PATH);
    }

    @Step("Авторизация курьера")
    public Response loginCourier(LoginRequest loginData) {
        return given()
                .baseUri(BASE_URL)
                .filter(new AllureRestAssured())
                .header("Content-Type", "application/json")
                .body(loginData)
                .when()
                .post(LOGIN_PATH);
    }

    @Step("Удаление курьера")
    public Response deleteCourier(LoginRequest loginData) {
        return given()
                .baseUri(BASE_URL)
                .filter(new AllureRestAssured())
                .header("Content-Type", "application/json")
                .body(loginData)
                .when()
                .delete(COURIER_PATH);
    }
}