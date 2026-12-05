package steps;

import io.qameta.allure.Step;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.logout.LogoutBodyModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;

import static config.Endpoints.LOGIN;
import static config.Endpoints.LOGOUT;
import static config.Endpoints.REGISTER;
import static io.restassured.RestAssured.given;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;
import static specs.logout.LogoutSpec.logoutRequestSpec;
import static specs.logout.LogoutSpec.successfulLogoutResponseSpec;
import static specs.registration.RegistrationSpec.registrationRequestSpec;
import static specs.registration.RegistrationSpec.successfulRegistrationResponseSpec;

public class AuthSteps {

    @Step("Зарегистрировать пользователя")
    public SuccessfulRegistrationResponseModel register(String username, String password) {
        RegistrationBodyModel data = new RegistrationBodyModel();
        data.setUsername(username);
        data.setPassword(password);

        return given(registrationRequestSpec)
                .body(data)
                .when()
                .post(REGISTER)
                .then()
                .statusCode(201)
                .spec(successfulRegistrationResponseSpec)
                .extract().as(SuccessfulRegistrationResponseModel.class);
    }

    @Step("Войти и получить токены")
    public SuccessfulLoginResponseModel login(String username, String password) {
        LoginBodyModel data = new LoginBodyModel();
        data.setUsername(username);
        data.setPassword(password);

        return given(loginRequestSpec)
                .body(data)
                .when()
                .post(LOGIN)
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().as(SuccessfulLoginResponseModel.class);
    }

    @Step("Выйти из аккаунта")
    public void logout(String refresh) {
        LogoutBodyModel data = new LogoutBodyModel();
        data.setRefresh(refresh);

        given(logoutRequestSpec)
                .body(data)
                .when()
                .post(LOGOUT)
                .then()
                .spec(successfulLogoutResponseSpec);
    }
}
