package site.nomoreparties.stellarburgers;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import site.nomoreparties.stellarburgers.model.CreateUserResponse;
import site.nomoreparties.stellarburgers.model.User;
import site.nomoreparties.stellarburgers.steps.Steps;

import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static site.nomoreparties.stellarburgers.generators.UserGenerator.*;

public class CreateUserTests extends Steps {

    private String token;

    @Test
    @DisplayName("Создание пользователя. Можно создать уникального пользователя")
    public void createUserWithAllParamsTest() {
        User user = randomUser();

        Response response = sendPostRequestAuthRegister(user);

        response.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true))
                .and()
                .assertThat().body("accessToken", notNullValue())
                .and()
                .assertThat().body("refreshToken", notNullValue())
                .and()
                .assertThat().body("user.email", equalTo(user.getEmail()))
                .and()
                .assertThat().body("user.name", equalTo(user.getName()));

        token = response.as(CreateUserResponse.class).getAccessToken();

    }

    @Test
    @DisplayName("Создание пользователя. Нельзя создать пользователя с E-mail уже зарегистрированного пользователя")
    public void createDuplicateUserTest() {
        User user1 = randomUser();
        User user2 = randomUser();
        user2.setEmail(user1.getEmail());

        Response response1 = sendPostRequestAuthRegister(user1);

        response1.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        Response response2 = sendPostRequestAuthRegister(user2);

        response2.then()
                .statusCode(403)
                .and()
                .assertThat().body("success", equalTo(false))
                .and()
                .assertThat().body("message", equalTo("User already exists"));

        token = response1.as(CreateUserResponse.class).getAccessToken();

    }

    @Test
    @DisplayName("Создание пользователя. Нельзя создать пользователя без заполнения любого из обязательных полей")
    public void createUserWithoutRequiredParamTest() {

        List<User> users = List.of(randomUserWithoutEmail(), randomUserWithoutName(), randomUserWithoutPassword());

        for (User user : users) {
            Response response = sendPostRequestAuthRegister(user);

            response.then()
                    .statusCode(403)
                    .and()
                    .assertThat().body("success", equalTo(false))
                    .and()
                    .assertThat().body("message", equalTo("Email, password and name are required fields"));

        }
    }

    @AfterEach
    public void tearDown() {
        if (token != null) {
            sendDeleteRequestAuthUser(token);
        }
    }
}
