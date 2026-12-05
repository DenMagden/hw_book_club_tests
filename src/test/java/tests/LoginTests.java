package tests;

import io.restassured.response.Response;
import io.restassured.specification.ResponseSpecification;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static config.Endpoints.LOGIN;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.requiredParametersPasswordLoginResponseSpec;
import static specs.login.LoginSpec.requiredParametersUsernameLoginResponseSpec;
import static specs.login.LoginSpec.wrongCredentialsLoginResponseSpec;
import static testdata.TestData.LOGIN_TOKEN_PREFIX;
import static testdata.TestData.LOGIN_WRONG_CREDENTIALS_ERROR;
import static testdata.TestData.REGISTRATION_BLANK_ERROR;
import static testdata.TestData.REGISTRATION_REQUIRED_ERROR;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LoginTests extends TestBase {

    String login_username;
    String login_password;

    @BeforeAll
    public void prepareTestData() {
        login_username = dataGenerator.generateLogin();
        login_password = dataGenerator.generatePassword();

        authSteps.register(login_username, login_password);
    }

    @Nested
    @DisplayName("Вход под учётной записью - позитивные сценарии")
    class Positive {

        @Test
        @DisplayName("Успешный вход в аккаунт")
        public void successfulLoginTest() {
            SuccessfulLoginResponseModel loginResponse =
                    authSteps.login(login_username, login_password);

            step("Проверка полей ответа", () -> {
                String actualAccess = loginResponse.getAccess();
                String actualRefresh = loginResponse.getRefresh();
                assertThat(loginResponse.getAccess()).startsWith(LOGIN_TOKEN_PREFIX);
                assertThat(loginResponse.getRefresh()).startsWith(LOGIN_TOKEN_PREFIX);
                assertThat(actualAccess).isNotEqualTo(actualRefresh);
            });
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("Вход под учётной записью - негативные сценарии")
    class Negative {

        Stream<Arguments> wrongCredentials() {
            return Stream.of(
                    Arguments.of("Неправильный логин", login_username + "_wrong", login_password),
                    Arguments.of("Неправильный пароль", login_username, login_password + "_wrong"),
                    Arguments.of("Неправильный логин и пароль", login_username + "_wrong", login_password + "_wrong")
            );
        }

        @ParameterizedTest(name = "{0}")
        @DisplayName("Некорректные учетные данные")
        @MethodSource("wrongCredentials")
        public void wrongCredentialsLoginTest(String scenario, String login, String password) {

            LoginBodyModel data = new LoginBodyModel();
            data.setUsername(login);
            data.setPassword(password);

            Response response = step("Войти с неверными учётными данными", () ->
                    given(loginRequestSpec)
                        .body(data)
                        .when()
                        .post(LOGIN));

            step("Проверить отказ во входе", () -> {
                response.then()
                        .spec(wrongCredentialsLoginResponseSpec)
                        .body("detail", equalTo(LOGIN_WRONG_CREDENTIALS_ERROR));
            });
        }

        Stream<Arguments> errorRegistrationData() {
            return Stream.of(
                    Arguments.of("Пустой логин", "", login_password, "username",
                            REGISTRATION_BLANK_ERROR, requiredParametersUsernameLoginResponseSpec),
                    Arguments.of("Пустой пароль", login_username, "", "password",
                            REGISTRATION_BLANK_ERROR, requiredParametersPasswordLoginResponseSpec),
                    Arguments.of("Не указан логин", null, login_password, "username",
                            REGISTRATION_REQUIRED_ERROR, requiredParametersUsernameLoginResponseSpec),
                    Arguments.of("Не указан пароль", login_username, null, "password",
                            REGISTRATION_REQUIRED_ERROR, requiredParametersPasswordLoginResponseSpec)
            );
        }

        @ParameterizedTest(name = "{0}")
        @DisplayName("Валидация данных при авторизации")
        @MethodSource("errorRegistrationData")
        void errorLoginTest(String scenario, String login, String password,
                            String errorField, String expectedErrorMessage,
                            ResponseSpecification responseSpec) {

            LoginBodyModel data = new LoginBodyModel();
            data.setUsername(login);
            data.setPassword(password);

            Response response = step("Отправить запрос на вход", () ->
                    given(loginRequestSpec)
                        .body(data)
                        .when()
                        .post(LOGIN));

            step("Проверить ошибку в поле " + errorField, () -> {
                response.then()
                        .spec(responseSpec)
                        .body(errorField + "[0]", equalTo(expectedErrorMessage));
            });
        }
    }
}
