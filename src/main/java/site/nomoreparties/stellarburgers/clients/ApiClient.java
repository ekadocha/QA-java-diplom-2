package site.nomoreparties.stellarburgers.clients;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import site.nomoreparties.stellarburgers.model.Order;
import site.nomoreparties.stellarburgers.model.User;
import site.nomoreparties.stellarburgers.model.UserCredentials;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class ApiClient {

    private static final String API_CREATE_USER = "/api/auth/register";
    private static final String API_LOGIN_USER = "/api/auth/login";
    private static final String API_USER_INFO = "/api/auth/user";
    private static final String API_USER_PASSWORD_RESET_REQUEST = "/api/password-reset";
    private static final String API_ORDERS = "/api/orders";
    private static final String API_INGREDIENTS = "/api/ingredients";

    public ApiClient() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
    }

    public Response createUser(User user) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(user)
                .when()
                .post(API_CREATE_USER);
    }

    public Response deleteUser(String token) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .header("authorization", token)
                .when()
                .delete(API_USER_INFO);
    }

    public Response loginUser(UserCredentials userCreds) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(userCreds)
                .when()
                .post(API_LOGIN_USER);
    }

    public Response changeAuthorizedUserParam(String token, Map body) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .header("authorization", token)
                .and()
                .body(body)
                .when()
                .patch(API_USER_INFO);
    }

    public Response changeUnauthorizedUserParam(Map body) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(body)
                .when()
                .patch(API_USER_INFO);
    }

    public Response resetAuthorizedUserPassword(String token, Map body) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .header("authorization", token)
                .and()
                .body(body)
                .when()
                .post(API_USER_PASSWORD_RESET_REQUEST);
    }

    public Response resetUnauthorizedUserPassword(Map body) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(body)
                .when()
                .post(API_USER_PASSWORD_RESET_REQUEST);
    }

    public Response createOrderByAuthorizedUser(String token, Order order) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .header("authorization", token)
                .and()
                .body(order)
                .when()
                .post(API_ORDERS);
    }

    public Response createOrderByUnauthorizedUser(Order order) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(order)
                .when()
                .post(API_ORDERS);
    }

    public Response getOrderByAuthorizedUser(String token) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .header("authorization", token)
                .when()
                .get(API_ORDERS);
    }

    public Response getOrderByUnauthorizedUser() {
        return given()
                .header("Content-type", "application/json")
                .when()
                .get(API_ORDERS);
    }

    public Response getIngredientList() {
        return given()
                .header("Content-type", "application/json")
                .when()
                .get(API_INGREDIENTS);
    }
}
