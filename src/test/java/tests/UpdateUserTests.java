package tests;

import io.restassured.specification.RequestSpecification;
import models.registration.SuccessfulRegistrationResponseModel;
import models.user.UpdateUserBodyModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;
import java.util.stream.Stream;

import static config.Endpoints.UPDATE_USER;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static specs.BaseSpec.baseRequestSpec;
import static specs.user.UpdateUserSpec.invalidUpdateResponseSpec;
import static specs.user.UpdateUserSpec.successfulUpdateResponseSpec;
import static testdata.TestData.INVALID_EMAIL_ERROR;
import static testdata.TestData.INVALID_USERNAME_ERROR;
import static testdata.TestData.REGISTRATION_BLANK_ERROR;
import static testdata.TestData.REGISTRATION_REQUIRED_ERROR;

class UpdateUserTests extends TestBase {

    private SuccessfulRegistrationResponseModel profile;
    private String accessToken;

    @BeforeEach
    void registerAndLogin() {
        String username = dataGenerator.generateLogin();
        String password = dataGenerator.generatePassword();
        profile = authSteps.register(username, password);
        accessToken = authSteps.login(username, password).getAccess();
    }

    private RequestSpecification authorizedRequest() {
        return given(baseRequestSpec).auth().oauth2(accessToken);
    }

    private UpdateUserBodyModel fullUpdate() {
        UpdateUserBodyModel data = new UpdateUserBodyModel();
        data.setUsername(dataGenerator.generateLogin() + "_" + profile.getId());
        data.setFirstName(dataGenerator.generateFirstName());
        data.setLastName(dataGenerator.generateLastName());
        data.setEmail(dataGenerator.generateEmail());
        return data;
    }

    @Nested
    @DisplayName("Обновление профиля — позитивные сценарии")
    class Positive {
        @Test
        @DisplayName("PUT обновляет все поля профиля")
        void fullUpdateTest() {
            UpdateUserBodyModel data = fullUpdate();
            authorizedRequest().body(data)
                    .when().put(UPDATE_USER)
                    .then().spec(successfulUpdateResponseSpec)
                    .body("id", equalTo(profile.getId()))
                    .body("username", equalTo(data.getUsername()))
                    .body("firstName", equalTo(data.getFirstName()))
                    .body("lastName", equalTo(data.getLastName()))
                    .body("email", equalTo(data.getEmail()));
        }

        @Test
        @DisplayName("PATCH обновляет только имя")
        void partialUpdateTest() {
            UpdateUserBodyModel data = new UpdateUserBodyModel();
            data.setFirstName(dataGenerator.generateFirstName());
            authorizedRequest().body(data)
                    .when().patch(UPDATE_USER)
                    .then().spec(successfulUpdateResponseSpec)
                    .body("id", equalTo(profile.getId()))
                    .body("firstName", equalTo(data.getFirstName()))
                    .body("username", equalTo(profile.getUsername()))
                    .body("lastName", equalTo(profile.getLastName()))
                    .body("email", equalTo(profile.getEmail()));
        }
    }

    @Nested
    @DisplayName("Обновление профиля — негативные сценарии")
    class Negative {

        @DisplayName("PUT без поля")
        @ParameterizedTest(name = "{0}")
        @ValueSource(strings = {"username", "firstName", "lastName", "email"})
        void missingPutFieldTest(String missingField) {
            UpdateUserBodyModel data = fullUpdate();
            switch (missingField) {
                case "username" -> data.setUsername(null);
                case "firstName" -> data.setFirstName(null);
                case "lastName" -> data.setLastName(null);
                case "email" -> data.setEmail(null);
                default -> throw new IllegalArgumentException(missingField);
            }

            authorizedRequest().body(data)
                    .when().put(UPDATE_USER)
                    .then().spec(invalidUpdateResponseSpec)
                    .body(missingField, contains(REGISTRATION_REQUIRED_ERROR));
        }

        static Stream<Arguments> invalidPatchData() {
            return Stream.of(
                    Arguments.of("Пустой логин", "username", "", REGISTRATION_BLANK_ERROR),
                    Arguments.of("Пробел в логине", "username", "two words", INVALID_USERNAME_ERROR),
                    Arguments.of("Email без домена", "email", "reader@", INVALID_EMAIL_ERROR),
                    Arguments.of("Email без @", "email", "reader.example.com", INVALID_EMAIL_ERROR)
            );
        }

        @DisplayName("PATCH — ")
        @ParameterizedTest(name = "{0}")
        @MethodSource("invalidPatchData")
        void invalidPatchFieldTest(String scenario, String field, String value, String expectedError) {
            authorizedRequest().body(Map.of(field, value))
                    .when().patch(UPDATE_USER)
                    .then().spec(invalidUpdateResponseSpec)
                    .body(field, contains(expectedError));
        }
    }
}
