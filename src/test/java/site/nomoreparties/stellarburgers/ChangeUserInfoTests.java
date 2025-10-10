package site.nomoreparties.stellarburgers;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import site.nomoreparties.stellarburgers.model.CreateUserResponse;
import site.nomoreparties.stellarburgers.model.User;
import site.nomoreparties.stellarburgers.steps.Steps;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static site.nomoreparties.stellarburgers.generators.UserGenerator.faker;
import static site.nomoreparties.stellarburgers.generators.UserGenerator.randomUser;

public class ChangeUserInfoTests extends Steps {

    private List<String> tokenList = new ArrayList<>();

    @Test
    @DisplayName("Изменение данных пользователя. Можно изменить E-mail пользователя, если пользователь авторизован")
    public void changeEmailAuthorizedUser() {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);
        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        tokenList.add(responseRegister.as(CreateUserResponse.class).getAccessToken());
        user.setEmail(faker.internet().safeEmailAddress());

        Response responseChangeEmail = sendPatchRequestAuthUserChangeEmailAuthorized(tokenList.get(0), user.getEmail());

        responseChangeEmail.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true))
                .and()
                .assertThat().body("user.email", equalTo(user.getEmail()))
                .and()
                .assertThat().body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Изменение данных пользователя. Можно изменить имя пользователя, если пользователь авторизован")
    public void changeNameAuthorizedUser() {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);
        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        tokenList.add(responseRegister.as(CreateUserResponse.class).getAccessToken());
        user.setName(faker.name().fullName());

        Response responseChangeName = sendPatchRequestAuthUserChangeNameAuthorized(tokenList.get(0), user.getName());

        responseChangeName.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true))
                .and()
                .assertThat().body("user.email", equalTo(user.getEmail()))
                .and()
                .assertThat().body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Изменение данных пользователя. Нельзя изменить E-mail пользователя, если пользователь не авторизован")
    public void changeEmailUnauthorizedUser() {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);
        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        tokenList.add(responseRegister.as(CreateUserResponse.class).getAccessToken());
        user.setEmail(faker.internet().safeEmailAddress());

        Response responseChangeEmail = sendPatchRequestAuthUserChangeEmailUnauthorized(user.getEmail());

        responseChangeEmail.then()
                .statusCode(401)
                .and()
                .assertThat().body("success", equalTo(false))
                .and()
                .assertThat().body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение данных пользователя. Нельзя изменить имя пользователя, если пользователь не авторизован")
    public void changeNameUnauthorizedUser() {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);
        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        tokenList.add(responseRegister.as(CreateUserResponse.class).getAccessToken());
        user.setName(faker.name().fullName());

        Response responseChangeName = sendPatchRequestAuthUserChangeNameUnauthorized(user.getName());

        responseChangeName.then()
                .statusCode(401)
                .and()
                .assertThat().body("success", equalTo(false))
                .and()
                .assertThat().body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение данных пользователя. Нельзя задать E-mail, который используется другим пользователем")
    public void changeEmailAlreadyUsed() {
        User user1 = randomUser();

        Response responseRegisterUser1 = sendPostRequestAuthRegister(user1);
        responseRegisterUser1.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        tokenList.add(responseRegisterUser1.as(CreateUserResponse.class).getAccessToken());

        User user2 = randomUser();

        Response responseRegisterUser2 = sendPostRequestAuthRegister(user2);
        responseRegisterUser2.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        tokenList.add(responseRegisterUser2.as(CreateUserResponse.class).getAccessToken());

        Response responseChangeEmailUser1 = sendPatchRequestAuthUserChangeEmailAuthorized(tokenList.get(0), user2.getEmail());

        responseChangeEmailUser1.then()
                .statusCode(403)
                .and()
                .assertThat().body("success", equalTo(false))
                .and()
                .assertThat().body("message", equalTo("User with such email already exists"));
    }

    @Test
    @DisplayName("Изменение данных пользователя. Можно запросить сброс пароля авторизованным пользователем")
    public void changePasswordAuthorizedUser() {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);
        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        tokenList.add(responseRegister.as(CreateUserResponse.class).getAccessToken());

        Response responseResetPassword = sendPostRequestPasswordResetAuthorizedUser(tokenList.get(0), user.getEmail());

        responseResetPassword.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true))
                .and()
                .assertThat().body("message", equalTo("Reset email sent"));
    }

    @Test
    @DisplayName("Изменение данных пользователя. Можно запросить сброс пароля неавторизованным пользователем")
    public void changePasswordUnauthorizedUser() {
        User user = randomUser();

        Response responseRegister = sendPostRequestAuthRegister(user);
        responseRegister.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true));

        tokenList.add(responseRegister.as(CreateUserResponse.class).getAccessToken());

        Response responseResetPassword = sendPostRequestPasswordResetUnauthorizedUser(user.getEmail());

        responseResetPassword.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true))
                .and()
                .assertThat().body("message", equalTo("Reset email sent"));
    }

    @Test
    @DisplayName("Изменение данных пользователя. Можно запросить сброс пароля с E-mail незарегистрированного пользователя")
    // логически больше похоже на баг и должно возвращаться, что такого пользователя не существует.
    // но в документации информации об этом нет, поэтому оставляю так.
    public void changePasswordUnregisteredUser() {
        Response responseResetPassword = sendPostRequestPasswordResetUnauthorizedUser(faker.internet().safeEmailAddress());

        responseResetPassword.then()
                .statusCode(200)
                .and()
                .assertThat().body("success", equalTo(true))
                .and()
                .assertThat().body("message", equalTo("Reset email sent"));
    }

    @AfterEach
    public void tearDown() {
        for (String token : tokenList) {
            sendDeleteRequestAuthUser(token);
        }
    }
}
