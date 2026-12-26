package api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.club.CreateClubBodyModel;
import models.club.UpdateClubBodyModel;

import static config.Endpoints.CLUBS;
import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;

public class ClubsApiClient {

    @Step("Удалить клуб по ID {id}")
    public Response deleteClub(String accessToken, int id) {
        return given(baseRequestSpec).auth().oauth2(accessToken)
                .pathParam("id", id)
                .when().delete(CLUBS + "{id}/");
    }

    @Step("Удалить клуб по ID {id} без авторизации")
    public Response deleteClubWithoutAuth(int id) {
        return given(baseRequestSpec)
                .pathParam("id", id)
                .when().delete(CLUBS + "{id}/");
    }

    @Step("Изменить данные клуба по ID {id}")
    public Response updateClub(String accessToken, int id, UpdateClubBodyModel data) {
        return given(baseRequestSpec).auth().oauth2(accessToken)
                .pathParam("id", id)
                .body(data)
                .when().put(CLUBS + "{id}/");
    }

    @Step("Изменить данные клуба по ID {id} без авторизации")
    public Response updateClubWithoutAuth(int id, UpdateClubBodyModel data) {
        return given(baseRequestSpec)
                .pathParam("id", id)
                .body(data)
                .when().put(CLUBS + "{id}/");
    }

    @Step("Получить клуб по ID {id}")
    public Response getClubById(String accessToken, int id) {
        return given(baseRequestSpec).auth().oauth2(accessToken)
                .pathParam("id", id)
                .when().get(CLUBS + "{id}/");
    }

    @Step("Получить клуб по ID {id} без авторизации")
    public Response getClubByIdWithoutAuth(int id) {
        return given(baseRequestSpec)
                .pathParam("id", id)
                .when().get(CLUBS + "{id}/");
    }

    @Step("Отправить запрос на создание клуба")
    public Response createClub(String accessToken, CreateClubBodyModel data) {
        return given(baseRequestSpec).auth().oauth2(accessToken)
                .body(data)
                .when().post(CLUBS);
    }

    @Step("Отправить запрос на создание клуба без авторизации")
    public Response createClubWithoutAuth(CreateClubBodyModel data) {
        return given(baseRequestSpec)
                .body(data)
                .when().post(CLUBS);
    }
}
