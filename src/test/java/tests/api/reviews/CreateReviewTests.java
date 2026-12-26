package tests.api.reviews;

import models.club.ClubResponseModel;
import models.club.CreateClubBodyModel;
import models.review.CreateReviewBodyModel;
import models.review.ReviewResponseModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import tests.TestBase;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static specs.club.CreateClubSpec.successfulCreateClubResponseSpec;
import static specs.review.CreateReviewSpec.invalidCreateReviewResponseSpec;
import static specs.review.CreateReviewSpec.unauthorizedCreateReviewResponseSpec;
import static specs.review.CreateReviewSpec.successfulCreateReviewResponseSpec;
import static testdata.TestData.REGISTRATION_REQUIRED_ERROR;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CreateReviewTests extends TestBase {

    private Integer ownerId;
    private Integer readerId;
    private String ownerUsername;
    private String readerUsername;
    private String ownerToken;
    private String readerToken;
    private Integer clubId;

    @BeforeAll
    void registerAndCreateClub() {
        CreateClubBodyModel data = dataGenerator.generateClubData();
        ownerUsername = dataGenerator.generateLogin();
        String password = dataGenerator.generatePassword();
        ownerId = api.users.register(ownerUsername, password).getId();
        ownerToken = api.auth.login(ownerUsername, password).getAccess();

        clubId = api.clubs.createClub(ownerToken, data)
                .then().spec(successfulCreateClubResponseSpec)
                .extract().as(ClubResponseModel.class).getId();

        readerUsername = dataGenerator.generateLogin();
        readerId = api.users.register(readerUsername, password).getId();
        readerToken = api.auth.login(readerUsername, password).getAccess();
    }

    @Nested
    @DisplayName("Оставить отзыв — позитивные сценарии")
    class Positive {

        @Test
        @DisplayName("Оставить отзыв для созданного клуба")
        void successfulCreateReviewTest() {
            CreateReviewBodyModel data = dataGenerator.generateReviewData(clubId);
            ReviewResponseModel review = api.reviews.createReview(readerToken, data)
                    .then()
                    .spec(successfulCreateReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);

            step("Проверить юзера, клуб и данные отзыва", () -> {
                assertThat(review.getId()).isPositive();
                assertThat(review.getClub()).isEqualTo(clubId);
                assertThat(review.getUser().getUsername()).isEqualTo(readerUsername);
                assertThat(review.getUser().getId()).isEqualTo(readerId);
                assertThat(review.getReview()).isEqualTo(data.getReview());
                assertThat(review.getAssessment()).isEqualTo(data.getAssessment());
                assertThat(review.getReadPages()).isEqualTo(data.getReadPages());
                assertThat(review.getCreated()).isNotNull();
                assertThat(review.getModified()).isNull();
            });
        }

        @Test
        @DisplayName("Владелец может оставить отзыв в своём клубе")
        void ownerCanReviewOwnClub() {
            CreateReviewBodyModel data = dataGenerator.generateReviewData(clubId);
            ReviewResponseModel review = api.reviews.createReview(ownerToken, data)
                    .then()
                    .spec(successfulCreateReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);

            step("Проверить юзера, клуб и данные отзыва", () -> {
                assertThat(review.getId()).isPositive();
                assertThat(review.getClub()).isEqualTo(clubId);
                assertThat(review.getUser().getUsername()).isEqualTo(ownerUsername);
                assertThat(review.getUser().getId()).isEqualTo(ownerId);
                assertThat(review.getReview()).isEqualTo(data.getReview());
                assertThat(review.getAssessment()).isEqualTo(data.getAssessment());
                assertThat(review.getReadPages()).isEqualTo(data.getReadPages());
                assertThat(review.getCreated()).isNotNull();
                assertThat(review.getModified()).isNull();
            });
        }
    }

    @Nested
    @DisplayName("Оставить отзыв — негативные сценарии")
    class Negative {

        @Test
        @DisplayName("Гость не может оставить отзыв")
        void guestCannotCreateReview() {
            api.reviews.createReviewWithoutAuth(dataGenerator.generateReviewData(clubId))
                    .then().spec(unauthorizedCreateReviewResponseSpec);
        }

        @Test
        @DisplayName("Для создания отзыва нужно указать клуб")
        void clubIsRequired() {
            api.reviews.createReview(readerToken, dataGenerator.generateReviewData(null))
                    .then().spec(invalidCreateReviewResponseSpec)
                    .body("club", contains(REGISTRATION_REQUIRED_ERROR));
        }
    }
}
