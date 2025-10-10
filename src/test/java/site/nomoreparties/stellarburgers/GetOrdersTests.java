package site.nomoreparties.stellarburgers;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import site.nomoreparties.stellarburgers.model.CreateUserResponse;
import site.nomoreparties.stellarburgers.model.Order;
import site.nomoreparties.stellarburgers.model.User;
import site.nomoreparties.stellarburgers.steps.Steps;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static site.nomoreparties.stellarburgers.generators.IngredientGenerator.randomIngredientIdByType;
import static site.nomoreparties.stellarburgers.generators.UserGenerator.randomUser;

public class GetOrdersTests extends Steps {

    private String token;

    @ParameterizedTest
    @CsvSource({
            "1, 1",
            "50, 50",
            "51, 50" // по требованиям должно выводиться максимум 50 последних заказов, но выводятся все 51
    })
    @DisplayName("Получение списка заказов. Можно получить список заказов авторизованным пользователем")
    public void getOrdersByAuthorizedUserTest(int createOrdersAmount, int expectedOrdersAmount) {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);

        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        token = responseRegister.as(CreateUserResponse.class).getAccessToken();
        Order order = new Order();
        order.setIngredients(List.of(randomIngredientIdByType("bun")));

        sendPostRequestOrdersAuthorizedUserSpecifiedNumberOfTimes(createOrdersAmount, token, order);

        Response responseGetOrders = sendGetRequestOrdersAuthorizedUser(token);

        responseGetOrders.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true))
                .and()
                .assertThat().body("orders", hasSize(expectedOrdersAmount))
                .and()
                .assertThat().body("total", notNullValue())
                .and()
                .assertThat().body("totalToday", notNullValue());

    }

    @Test
    @DisplayName("Получение списка заказов. Нельзя получить список заказов неавторизованным пользователем")
    public void getOrdersByUnauthorizedUserTest() {

        Response responseGetOrders = sendGetRequestOrdersUnauthorizedUser();

        responseGetOrders.then()
                .statusCode(401)
                .and()
                .assertThat().body("success", equalTo(false))
                .and()
                .assertThat().body("message", equalTo("You should be authorised"));

    }

    @AfterEach
    public void tearDown() {
        if (token != null) {
            sendDeleteRequestAuthUser(token);
        }
    }
}
