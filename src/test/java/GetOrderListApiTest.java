import api.OrderApi;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertThat;

@DisplayName("Тесты API получения списка заказов")
public class GetOrderListApiTest {

    @Test
    @Description("Проверка получения списка заказов")
    public void shouldReturnOrderList() {
        OrderApi orderApi = new OrderApi();

        Response response = orderApi.getOrderList();

        response.then()
                .statusCode(200)
                .body("orders", notNullValue());
    }
}