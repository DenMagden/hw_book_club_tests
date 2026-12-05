package tests;

import io.restassured.response.Response;
import models.logout.LogoutBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static config.Endpoints.LOGOUT;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static specs.logout.LogoutSpec.invalidLogoutResponseSpec;
import static specs.logout.LogoutSpec.logoutRequestSpec;
import static specs.logout.LogoutSpec.refreshFieldErrorResponseSpec;
import static testdata.TestData.LOGOUT_INVALID_TOKEN_CODE;
import static testdata.TestData.LOGOUT_INVALID_TOKEN_ERROR;
import static testdata.TestData.REGISTRATION_BLANK_ERROR;
import static testdata.TestData.REGISTRATION_REQUIRED_ERROR;

public class LogoutTests extends TestBase {

    @Nested
    @DisplayName("Выход из аккаунта (logout) - позитивные сценарии")
    class Positive {

        @Test
        @DisplayName("Успешный выход из аккаунта")
        public void successfulLogoutTest() {
            String username = dataGenerator.generateLogin();
            String password = dataGenerator.generatePassword();
            authSteps.register(username, password);

            String refreshToken = authSteps.login(username, password).getRefresh();

            authSteps.logout(refreshToken);
        }
    }

    @Nested
    @DisplayName("Выход из аккаунта (logout) - негативные сценарии")
    class Negative {

        @Test
        @DisplayName("Пустой refresh-токен")
        void blankRefreshTokenTest() {
            LogoutBodyModel data = new LogoutBodyModel();
            data.setRefresh("");

            Response response = step("Отправить пустой refresh-токен", () ->
                    given(logoutRequestSpec)
                        .body(data)
                        .when()
                        .post(LOGOUT));

            step("Проверить ошибку пустого токена", () -> {
                response.then()
                        .spec(refreshFieldErrorResponseSpec)
                        .body("refresh", contains(REGISTRATION_BLANK_ERROR));
            });
        }

        @Test
        @DisplayName("Некорректный refresh-токен")
        void invalidRefreshTokenTest() {
            LogoutBodyModel data = new LogoutBodyModel();
            data.setRefresh("invalid-token");

            Response response = step("Отправить некорректный refresh-токен", () ->
                    given(logoutRequestSpec)
                        .body(data)
                        .when()
                        .post(LOGOUT));

            step("Проверить код и сообщение об ошибке токена", () -> {
                response.then()
                        .spec(invalidLogoutResponseSpec)
                        .body("detail", equalTo(LOGOUT_INVALID_TOKEN_ERROR))
                        .body("code", equalTo(LOGOUT_INVALID_TOKEN_CODE));
            });
        }

        @Test
        @DisplayName("Не указан refresh-токен")
        void missingRefreshTokenTest() {
            Response response = step("Отправить запрос без refresh-токена", () ->
                    given(logoutRequestSpec)
                        .body(Map.of())
                        .when()
                        .post(LOGOUT));

            step("Проверить ошибку обязательного поля refresh", () -> {
                response.then()
                        .spec(refreshFieldErrorResponseSpec)
                        .body("refresh", contains(REGISTRATION_REQUIRED_ERROR));
            });
        }
    }

}

