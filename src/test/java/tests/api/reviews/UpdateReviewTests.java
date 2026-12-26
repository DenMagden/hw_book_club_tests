package tests.api.reviews;

import models.club.ClubResponseModel;
import models.review.ReviewBodyModel;
import models.review.ReviewResponseModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import tests.TestBase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static specs.club.CreateClubSpec.successfulCreateClubResponseSpec;
import static specs.review.CreateReviewSpec.successfulCreateReviewResponseSpec;
import static specs.review.GetReviewSpec.successfulGetReviewResponseSpec;
import static specs.review.UpdateReviewSpec.forbiddenUpdateReviewResponseSpec;
import static specs.review.UpdateReviewSpec.invalidUpdateReviewResponseSpec;
import static specs.review.UpdateReviewSpec.successfulUpdateReviewResponseSpec;
import static specs.review.UpdateReviewSpec.unauthorizedUpdateReviewResponseSpec;
import static specs.review.UpdateReviewSpec.updateReviewNotFoundResponseSpec;
import static testdata.TestData.REGISTRATION_REQUIRED_ERROR;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UpdateReviewTests extends TestBase {
    private String ownerToken;
    private String authorToken;
    private String readerToken;
    private ReviewResponseModel created;

    @BeforeAll
    void registerUsers() {
        ownerToken = registerUser();
        authorToken = registerUser();
        readerToken = registerUser();
    }

    private String registerUser() {
        String username = dataGenerator.generateLogin();
        String password = dataGenerator.generatePassword();
        api.users.register(username, password);
        return api.auth.login(username, password).getAccess();
    }

    @BeforeEach
    void createClubAndReview() {
        int clubId = api.clubs.createClub(ownerToken, dataGenerator.generateClubData())
                .then().spec(successfulCreateClubResponseSpec)
                .extract().as(ClubResponseModel.class).getId();
        created = api.reviews.createReview(authorToken, dataGenerator.generateReviewData(clubId))
                .then().spec(successfulCreateReviewResponseSpec)
                .extract().as(ReviewResponseModel.class);
    }

    @Nested
    @DisplayName("Изменение отзыва — позитивные сценарии")
    class Positive {

        @Test
        @DisplayName("Автор может изменить свой отзыв")
        void authorCanUpdate() {
            ReviewBodyModel data = dataGenerator.generateReviewData(created.getClub());
            data.setReview(created.getReview() + " Updated.");
            ReviewResponseModel updated = api.reviews.updateReview(authorToken, created.getId(), data)
                    .then().spec(successfulUpdateReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(updated.getId()).isEqualTo(created.getId());
            assertThat(updated.getUser()).isEqualTo(created.getUser());
            assertThat(updated.getClub()).isEqualTo(created.getClub());
            assertThat(updated.getCreated()).isEqualTo(created.getCreated());
            assertThat(updated.getReview()).isEqualTo(data.getReview());
            assertThat(updated.getAssessment()).isEqualTo(data.getAssessment());
            assertThat(updated.getReadPages()).isEqualTo(data.getReadPages());
            assertThat(updated.getModified()).isNotNull();

            ReviewResponseModel saved = api.reviews.getReviewById(authorToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(updated);
        }
    }

    @Nested
    @DisplayName("Изменение отзыва — негативные сценарии")
    class Negative {

        @Test
        @DisplayName("Владелец клуба не может изменить отзыв другого автора")
        void clubOwnerCannotUpdate() {
            ReviewBodyModel data = dataGenerator.generateReviewData(created.getClub());
            data.setReview(created.getReview() + " Updated.");
            api.reviews.updateReview(ownerToken, created.getId(), data)
                    .then().spec(forbiddenUpdateReviewResponseSpec);

            ReviewResponseModel saved = api.reviews.getReviewById(authorToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }

        @Test
        @DisplayName("Другой пользователь не может изменить отзыв другого автора")
        void readerCannotUpdate() {
            ReviewBodyModel data = dataGenerator.generateReviewData(created.getClub());
            data.setReview(created.getReview() + " Updated.");
            api.reviews.updateReview(readerToken, created.getId(), data)
                    .then().spec(forbiddenUpdateReviewResponseSpec);

            ReviewResponseModel saved = api.reviews.getReviewById(authorToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }

        @Test
        @DisplayName("Гость не может изменить отзыв другого автора")
        void guestCannotUpdate() {
            ReviewBodyModel data = dataGenerator.generateReviewData(created.getClub());
            data.setReview(created.getReview() + " Updated.");
            api.reviews.updateReviewWithoutAuth(created.getId(), data)
                    .then().spec(unauthorizedUpdateReviewResponseSpec);

            ReviewResponseModel saved = api.reviews.getReviewById(authorToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }

        @Test
        @DisplayName("При изменении отзыва обязателен клуб")
        void clubIsRequired() {
            ReviewBodyModel data = dataGenerator.generateReviewData(null);
            api.reviews.updateReview(authorToken, created.getId(), data)
                    .then().spec(invalidUpdateReviewResponseSpec)
                    .body("club", contains(REGISTRATION_REQUIRED_ERROR));
        }

        @Test
        @DisplayName("Несуществующий отзыв возвращает 404")
        void missingReview() {
            api.reviews.updateReview(authorToken, 0, dataGenerator.generateReviewData(created.getClub()))
                    .then().spec(updateReviewNotFoundResponseSpec);
        }
    }
}
