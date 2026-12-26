package api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import models.user.UpdateUserBodyModel;

import static config.Endpoints.REGISTER;
import static config.Endpoints.UPDATE_USER;
import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.registration.RegistrationSpec.successfulRegistrationResponseSpec;

public class UsersApiClient {

    @Step("Зарегистрировать пользователя")
    public SuccessfulRegistrationResponseModel register(String username, String password) {
        RegistrationBodyModel data = new RegistrationBodyModel();
        data.setUsername(username);
        data.setPassword(password);

        return given(baseRequestSpec)
                .body(data)
                .when()
                .post(REGISTER)
                .then()
                .statusCode(201)
                .spec(successfulRegistrationResponseSpec)
                .extract().as(SuccessfulRegistrationResponseModel.class);
    }

    @Step("Отправить PUT для обновления профиля")
    public Response updateProfile(String accessToken, UpdateUserBodyModel data) {
        return authorizedRequest(accessToken)
                .body(data)
                .when()
                .put(UPDATE_USER);
    }

    @Step("Отправить PATCH для обновления профиля")
    public Response patchProfile(String accessToken, Object data) {
        return authorizedRequest(accessToken)
                .body(data)
                .when()
                .patch(UPDATE_USER);
    }

    private RequestSpecification authorizedRequest(String accessToken) {
        return given(baseRequestSpec)
                .auth()
                .oauth2(accessToken);
    }
}
