package site.nomoreparties.stellarburgers.steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import site.nomoreparties.stellarburgers.clients.ApiClient;
import site.nomoreparties.stellarburgers.model.Order;
import site.nomoreparties.stellarburgers.model.User;
import site.nomoreparties.stellarburgers.model.UserCredentials;

import java.util.Map;

import static site.nomoreparties.stellarburgers.generators.UserGenerator.faker;

public class Steps {

    private ApiClient apiClient = new ApiClient();

    @Step("Отправить POST запрос на /api/auth/register")
    public Response sendPostRequestAuthRegister(User user) {
        return apiClient.createUser(user);
    }

    @Step("Отправить DELETE запрос на /api/auth/user")
    public Response sendDeleteRequestAuthUser(String token) {
        return apiClient.deleteUser(token);
    }

    @Step("Отправить POST запрос на /api/auth/login")
    public Response sendPostRequestAuthLogin(User user) {
        return apiClient.loginUser(UserCredentials.fromUser(user));
    }

    @Step("Отправить POST запрос на /api/auth/login с неверным паролем")
    public Response sendPostRequestAuthLoginWrongPassword(User user) {
        user.setPassword(faker.internet().password(11, 12));
        return apiClient.loginUser(UserCredentials.fromUser(user));
    }

    @Step("Отправить POST запрос на /api/auth/login с неверным E-mail")
    public Response sendPostRequestAuthLoginWrongEmail(User user) {
        user.setEmail(faker.internet().safeEmailAddress());
        return apiClient.loginUser(UserCredentials.fromUser(user));
    }

    @Step("Отправить авторизованным пользователем PATCH запрос на /api/auth/user с новым E-mail")
    public Response sendPatchRequestAuthUserChangeEmailAuthorized(String token, String email) {
        Map<String, String> body = Map.of("email", email);
        return apiClient.changeAuthorizedUserParam(token, body);
    }

    @Step("Отправить авторизованным пользователем PATCH запрос на /api/auth/user с новым именем")
    public Response sendPatchRequestAuthUserChangeNameAuthorized(String token, String name) {
        Map<String, String> body = Map.of("name", name);
        return apiClient.changeAuthorizedUserParam(token, body);
    }

    @Step("Отправить авторизованным пользователем POST запрос на /api/password-reset")
    public Response sendPostRequestPasswordResetAuthorizedUser(String token, String email) {
        Map<String, String> body = Map.of("email", email);
        return apiClient.resetAuthorizedUserPassword(token, body);
    }

    @Step("Отправить неавторизованным пользователем PATCH запрос на /api/auth/user с новым E-mail")
    public Response sendPatchRequestAuthUserChangeEmailUnauthorized(String email) {
        Map<String, String> body = Map.of("email", email);
        return apiClient.changeUnauthorizedUserParam(body);
    }

    @Step("Отправить неавторизованным пользователем PATCH запрос на /api/auth/user с новым именем")
    public Response sendPatchRequestAuthUserChangeNameUnauthorized(String name) {
        Map<String, String> body = Map.of("name", name);
        return apiClient.changeUnauthorizedUserParam(body);
    }

    @Step("Отправить неавторизованным пользователем POST запрос на /api/password-reset")
    public Response sendPostRequestPasswordResetUnauthorizedUser(String email) {
        Map<String, String> body = Map.of("email", email);
        return apiClient.resetUnauthorizedUserPassword(body);
    }

    @Step("Отправить авторизованным пользователем POST запрос на /api/orders")
    public Response sendPostRequestOrdersAuthorizedUser(String token, Order order) {
        return apiClient.createOrderByAuthorizedUser(token, order);
    }

    @Step("Отправить авторизованным пользователем POST запрос на /api/orders N раз")
    public void sendPostRequestOrdersAuthorizedUserSpecifiedNumberOfTimes(int n, String token, Order order) {
        for (int i = 0; i < n; i++) {
            apiClient.createOrderByAuthorizedUser(token, order);
        }
    }

    @Step("Отправить неавторизованным пользователем POST запрос на /api/orders")
    public Response sendPostRequestOrdersUnauthorizedUser(Order order) {
        return apiClient.createOrderByUnauthorizedUser(order);
    }

    @Step("Отправить авторизованным пользователем GET запрос на /api/orders")
    public Response sendGetRequestOrdersAuthorizedUser(String token) {
        return apiClient.getOrderByAuthorizedUser(token);
    }

    @Step("Отправить неавторизованным пользователем GET запрос на /api/orders")
    public Response sendGetRequestOrdersUnauthorizedUser() {
        return apiClient.getOrderByUnauthorizedUser();
    }
}
