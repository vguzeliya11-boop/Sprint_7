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
import utils.RetryHelper;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertThat;

@DisplayName("Тесты API авторизации курьера")
public class LoginCourierApiTest {

    private CourierApi courierApi;
    private String testLogin;
    private String testPassword;

    @Before
    public void setUp() {
        courierApi = new CourierApi();
        testLogin = DataGenerator.generateUniqueLogin();
        testPassword = DataGenerator.generateUniquePassword();

        CourierRequest courier = new CourierRequest(testLogin, testPassword, "Тест");
        // ✅ Retry на создание: если сервер вернёт 504 при создании —
        // весь класс не упадёт, а повторит попытку
        RetryHelper.executeWithRetry(() -> courierApi.createCourier(courier));

        // ✅ Пауза, чтобы сервер успел зафиксировать курьера в базе
        // до первого логина (снимает race condition «создали → сразу логинимся»)
        sleep(2000);
    }

    @After
    public void tearDown() {
        // ✅ Retry на удаление: гарантируем, что тестовые данные очищены
        RetryHelper.executeWithRetry(
                () -> courierApi.deleteCourier(new LoginRequest(testLogin, testPassword))
        );
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    @Description("Проверка успешного входа с валидными данными")
    public void shouldLoginSuccessfully() {
        LoginRequest loginData = new LoginRequest(testLogin, testPassword);

        // ✅ Retry: если логин вернёт 504 — повторим до 3 раз
        Response response = RetryHelper.executeWithRetry(
                () -> courierApi.loginCourier(loginData)
        );

        response.then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Ошибка при авторизации без логина")
    @Description("Проверка ошибки 400 при отсутствии логина")
    public void shouldReturnErrorForMissingLogin() {
        LoginRequest loginData = new LoginRequest("", testPassword);

        Response response = RetryHelper.executeWithRetry(
                () -> courierApi.loginCourier(loginData)
        );

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Ошибка при авторизации без пароля")
    @Description("Проверка ошибки 400 при отсутствии пароля")
    public void shouldReturnErrorForMissingPassword() {
        LoginRequest loginData = new LoginRequest(testLogin, "");

        Response response = RetryHelper.executeWithRetry(
                () -> courierApi.loginCourier(loginData)
        );

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Ошибка при авторизации с неверным логином")
    @Description("Проверка ошибки 404 при неправильном логине")
    public void shouldReturnErrorForWrongLogin() {
        LoginRequest loginData = new LoginRequest(
                "wrong_login_" + DataGenerator.generateUniqueLogin(), testPassword);

        Response response = RetryHelper.executeWithRetry(
                () -> courierApi.loginCourier(loginData)
        );

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка при авторизации с неверным паролем")
    @Description("Проверка ошибки 404 при неправильном пароле")
    public void shouldReturnErrorForWrongPassword() {
        LoginRequest loginData = new LoginRequest(testLogin, "wrong_password_123");

        Response response = RetryHelper.executeWithRetry(
                () -> courierApi.loginCourier(loginData)
        );

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка при авторизации несуществующего пользователя")
    @Description("Проверка ошибки 404 для несуществующего курьера")
    public void shouldReturnErrorForNonExistentUser() {
        LoginRequest loginData = new LoginRequest(
                "nonexistent_" + DataGenerator.generateUniqueLogin(),
                DataGenerator.generateUniquePassword()
        );

        Response response = RetryHelper.executeWithRetry(
                () -> courierApi.loginCourier(loginData)
        );

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    // ✅ Вспомогательный метод, чтобы не дублировать try/catch в @Before
    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}