package tests;

import io.restassured.response.Response;
import io.restassured.specification.ResponseSpecification;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import testdata.DataGenerator;

import java.util.stream.Stream;

import static config.Endpoints.REGISTER;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static specs.registration.RegistrationSpec.registrationRequestSpec;
import static specs.registration.RegistrationSpec.requiredParametersPasswordRegistrationResponseSpec;
import static specs.registration.RegistrationSpec.requiredParametersUsernameRegistrationResponseSpec;
import static testdata.TestData.REGISTRATION_BLANK_ERROR;
import static testdata.TestData.REGISTRATION_IP_REGEXP;
import static testdata.TestData.REGISTRATION_REQUIRED_ERROR;

public class RegistrationTests extends TestBase {

    private final DataGenerator dataGenerator = new DataGenerator();

    String username;
    String password;

    @BeforeEach
    public void prepareTestData() {
        username = dataGenerator.generateLogin();
        password = dataGenerator.generatePassword();
    }

    @Nested
    @DisplayName("Регистрация - позитивные сценарии")
    class Positive {

        @Test
        @DisplayName("Успешная регистрация")
        public void successfulRegistrationTest() {
            SuccessfulRegistrationResponseModel registrationResponse =
                    authSteps.register(username, password);

            step("Проверка полей ответа", () -> {
                assertThat(registrationResponse.getId()).isGreaterThan(0);
                assertThat(registrationResponse.getUsername()).isEqualTo(username);
                assertThat(registrationResponse.getFirstName()).isEqualTo("");
                assertThat(registrationResponse.getLastName()).isEqualTo("");
                assertThat(registrationResponse.getEmail()).isEqualTo("");
                assertThat(registrationResponse.getRemoteAddr()).matches(REGISTRATION_IP_REGEXP);
            });
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("Регистрация - негативные сценарии")
    class Negative {

        Stream<Arguments> invalidRegistrationData() {

            String validLogin = dataGenerator.generateLogin();
            String validPassword = dataGenerator.generatePassword();

            return Stream.of(
                    Arguments.of("Пустой логин", "", validPassword, "username",
                            REGISTRATION_BLANK_ERROR, requiredParametersUsernameRegistrationResponseSpec),
                    Arguments.of("Пустой пароль", validLogin, "", "password",
                            REGISTRATION_BLANK_ERROR, requiredParametersPasswordRegistrationResponseSpec),
                    Arguments.of("Не указан логин", null, validPassword, "username",
                            REGISTRATION_REQUIRED_ERROR, requiredParametersUsernameRegistrationResponseSpec),
                    Arguments.of("Не указан пароль", validLogin, null, "password",
                            REGISTRATION_REQUIRED_ERROR, requiredParametersPasswordRegistrationResponseSpec)
            );
        }

        @ParameterizedTest(name = "{0}")
        @DisplayName("Валидация данных при регистрации")
        @MethodSource("invalidRegistrationData")
        void unsuccessfulRegistrationTest(String scenario, String login, String password,
                                          String errorField, String expectedErrorMessage,
                                          ResponseSpecification responseSpec) {

            RegistrationBodyModel data = new RegistrationBodyModel();
            data.setUsername(login);
            data.setPassword(password);

            Response response = step("Отправить запрос регистрации", () ->
                    given(registrationRequestSpec)
                        .body(data)
                        .when()
                        .post(REGISTER));

            step("Проверить ошибку в поле " + errorField, () -> {
                response.then()
                        .spec(responseSpec)
                        .body(errorField + "[0]", equalTo(expectedErrorMessage));
            });
        }

        @Test
        @DisplayName("Редирект при отсутствии слеша в URL")
        void redirectRegistrationTest() {

            Response response = step("Отправить запрос регистрации без завершающего слеша", () ->
                    given(registrationRequestSpec)
                        .redirects().follow(false)
                        .when()
                        .post("/users/register"));

            step("Проверить редирект со статусом 301", () -> {
                response.then()
                        .statusCode(301);
            });
        }

        @Test
        @DisplayName("Регистрация по несуществующему эндпоинту")
        void invalidRegistrationEndpointTest() {

            Response response = step("Отправить запрос на несуществующий адрес", () ->
                    given(registrationRequestSpec)
                        .when()
                        .post("/users/register/super"));

            step("Проверить статус 404", () -> {
                response.then()
                        .statusCode(404);
            });
        }
    }
}
