import api.OrderApi;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.OrderRequest;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import utils.DataGenerator;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertThat;

@RunWith(Parameterized.class)
@DisplayName("Тесты API создания заказа с параметризацией")
public class CreateOrderApiTest {

    private final List<String> colors;
    private final String testCaseName;

    public CreateOrderApiTest(List<String> colors, String testCaseName) {
        this.colors = colors;
        this.testCaseName = testCaseName;
    }

    @Parameterized.Parameters(name = "{1}")
    public static Collection<Object[]> testData() {
        return Arrays.asList(new Object[][]{
                {Collections.singletonList("BLACK"), "Только черный цвет"},
                {Collections.singletonList("GREY"), "Только серый цвет"},
                {Arrays.asList("BLACK", "GREY"), "Оба цвета"},
                {null, "Без указания цвета"}
        });
    }

    @Test
    @Description("Проверка создания заказа с различными вариантами цветов")
    public void shouldCreateOrderWithDifferentColors() {
        OrderApi orderApi = new OrderApi();

        OrderRequest order = new OrderRequest(
                DataGenerator.generateRandomFirstName(),
                DataGenerator.generateRandomLastName(),
                DataGenerator.generateRandomAddress(),
                DataGenerator.generateRandomMetroStation(),
                DataGenerator.generateRandomPhone(),
                5,
                DataGenerator.generateRandomDay(),
                "Тестовый заказ: " + testCaseName,
                colors
        );

        Response response = orderApi.createOrder(order);

        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }
}