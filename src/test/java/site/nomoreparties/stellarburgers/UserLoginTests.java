package site.nomoreparties.stellarburgers;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import site.nomoreparties.stellarburgers.model.CreateUserResponse;
import site.nomoreparties.stellarburgers.model.User;
import site.nomoreparties.stellarburgers.steps.Steps;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static site.nomoreparties.stellarburgers.generators.UserGenerator.randomUser;

public class UserLoginTests extends Steps {

    private String token;

    @Test
    @DisplayName("Авторизация пользователя. Можно авторизоваться зарегистрированным пользователем")
    public void authUserWithCorrectCredentialsTest() {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);
        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        Response responseLogin = sendPostRequestAuthLogin(user);
        responseLogin.then()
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

        token = responseRegister.as(CreateUserResponse.class).getAccessToken();

    }

    @Test
    @DisplayName("Авторизация пользователя. Нельзя авторизоваться пользователем с неподходящим E-mail")
    public void authUserWithWrongEmailTest() {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);
        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        Response responseLoginWrongEmail = sendPostRequestAuthLoginWrongEmail(user);
        responseLoginWrongEmail.then()
                .statusCode(401)
                .and()
                .assertThat().body("success", equalTo(false))
                .and()
                .assertThat().body("message", equalTo("email or password are incorrect"));

        token = responseRegister.as(CreateUserResponse.class).getAccessToken();

    }

    @Test
    @DisplayName("Авторизация пользователя. Нельзя авторизоваться пользователем с неподходящим паролем")
    public void authUserWithWrongPasswordTest() {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);
        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        Response responseLoginWrongPassword = sendPostRequestAuthLoginWrongPassword(user);
        responseLoginWrongPassword.then()
                .statusCode(401)
                .and()
                .assertThat().body("success", equalTo(false))
                .and()
                .assertThat().body("message", equalTo("email or password are incorrect"));

        token = responseRegister.as(CreateUserResponse.class).getAccessToken();

    }

    @AfterEach
    public void tearDown() {
        sendDeleteRequestAuthUser(token);
    }
}
