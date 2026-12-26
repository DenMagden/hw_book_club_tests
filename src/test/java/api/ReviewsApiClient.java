package api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.review.CreateReviewBodyModel;
import models.review.ReviewBodyModel;

import static config.Endpoints.REVIEWS;
import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;

public class ReviewsApiClient {

    @Step("Оставить отзыв")
    public Response createReview(String accessToken, CreateReviewBodyModel data) {
        return given(baseRequestSpec).auth().oauth2(accessToken)
                .body(data)
                .when().post(REVIEWS);
    }

    @Step("Оставить отзыв без авторизации")
    public Response createReviewWithoutAuth(CreateReviewBodyModel data) {
        return given(baseRequestSpec)
                .body(data)
                .when().post(REVIEWS);
    }

    @Step("Получить отзыв по ID {id}")
    public Response getReviewById(String token, int id) {
        return given(baseRequestSpec).auth().oauth2(token)
                .pathParam("id", id)
                .when().get(REVIEWS + "{id}/");
    }

    @Step("Получить отзыв по ID {id} без авторизации")
    public Response getReviewByIdWithoutAuth(int id) {
        return given(baseRequestSpec)
                .pathParam("id", id)
                .when().get(REVIEWS + "{id}/");
    }

    @Step("Изменить отзыв по ID {id}")
    public Response updateReview(String token, int id, ReviewBodyModel data) {
        return given(baseRequestSpec).auth().oauth2(token)
                .pathParam("id", id)
                .body(data)
                .when().put(REVIEWS + "{id}/");
    }

    @Step("Изменить отзыв по ID {id} без авторизации")
    public Response updateReviewWithoutAuth(int id, ReviewBodyModel data) {
        return given(baseRequestSpec)
                .pathParam("id", id)
                .body(data)
                .when().put(REVIEWS + "{id}/");
    }

    @Step("Удалить отзыв по ID {id}")
    public Response deleteReview(String token, int id) {
        return given(baseRequestSpec).auth().oauth2(token)
                .pathParam("id", id)
                .when().delete(REVIEWS + "{id}/");
    }

    @Step("Удалить отзыв по ID {id} без авторизации")
    public Response deleteReviewWithoutAuth(int id) {
        return given(baseRequestSpec)
                .pathParam("id", id)
                .when().delete(REVIEWS + "{id}/");
    }
}
