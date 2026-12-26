package api;

import io.qameta.allure.Step;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.logout.LogoutBodyModel;

import static config.Endpoints.LOGIN;
import static config.Endpoints.LOGOUT;
import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;
import static specs.logout.LogoutSpec.successfulLogoutResponseSpec;

public class AuthApiClient {

    @Step("Войти и получить токены")
    public SuccessfulLoginResponseModel login(String username, String password) {
        LoginBodyModel data = new LoginBodyModel();
        data.setUsername(username);
        data.setPassword(password);

        return given(baseRequestSpec)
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

        given(baseRequestSpec)
                .body(data)
                .when()
                .post(LOGOUT)
                .then()
                .spec(successfulLogoutResponseSpec);
    }
}

