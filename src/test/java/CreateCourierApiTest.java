import api.CourierApi;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.CourierRequest;
import model.LoginRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.DataGenerator;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertThat;

@DisplayName("Тесты API создания курьера")
public class CreateCourierApiTest {

    private CourierApi courierApi;
    private String testLogin;
    private String testPassword;
    private String testFirstName;

    @Before
    public void setUp() {
        courierApi = new CourierApi();
        testLogin = DataGenerator.generateUniqueLogin();
        testPassword = DataGenerator.generateUniquePassword();
        testFirstName = DataGenerator.generateRandomFirstName();
    }

    @After
    public void tearDown() {
        courierApi.deleteCourier(new LoginRequest(testLogin, testPassword));
    }

    @Test
    @DisplayName("Успешное создание курьера")
    @Description("Проверка создания курьера с валидными данными")
    public void shouldCreateCourierSuccessfully() {
        CourierRequest courier = new CourierRequest(testLogin, testPassword, testFirstName);

        Response response = courierApi.createCourier(courier);

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Создание курьера без имени")
    @Description("Проверка создания курьера без поля firstName")
    public void shouldCreateCourierWithoutFirstName() {
        CourierRequest courier = new CourierRequest(testLogin, testPassword);

        Response response = courierApi.createCourier(courier);

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Ошибка при создании дубликата курьера")
    @Description("Проверка ошибки 409 при попытке создать курьера с существующим логином")
    public void shouldReturnErrorForDuplicateCourier() {
        CourierRequest courier = new CourierRequest(testLogin, testPassword, testFirstName);
        courierApi.createCourier(courier);

        Response response = courierApi.createCourier(courier);

        response.then()
                .statusCode(409)
                .body("message", containsString("Этот логин уже используется"));
    }

    @Test
    @DisplayName("Ошибка при создании курьера без логина")
    @Description("Проверка ошибки 400 при отсутствии логина")
    public void shouldReturnErrorForMissingLogin() {
        CourierRequest courier = new CourierRequest("", testPassword, testFirstName);

        Response response = courierApi.createCourier(courier);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Ошибка при создании курьера без пароля")
    @Description("Проверка ошибки 400 при отсутствии пароля")
    public void shouldReturnErrorForMissingPassword() {
        CourierRequest courier = new CourierRequest(testLogin, "", testFirstName);

        Response response = courierApi.createCourier(courier);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Ошибка при создании курьера без логина и пароля")
    @Description("Проверка ошибки 400 при отсутствии обоих полей")
    public void shouldReturnErrorForMissingLoginAndPassword() {
        CourierRequest courier = new CourierRequest("", "", testFirstName);

        Response response = courierApi.createCourier(courier);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}