package tests.api.reviews;

import models.club.ClubResponseModel;
import models.review.ReviewResponseModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import tests.TestBase;

import static org.assertj.core.api.Assertions.assertThat;
import static specs.club.CreateClubSpec.successfulCreateClubResponseSpec;
import static specs.review.CreateReviewSpec.successfulCreateReviewResponseSpec;
import static specs.review.DeleteReviewSpec.deleteReviewNotFoundResponseSpec;
import static specs.review.DeleteReviewSpec.forbiddenDeleteReviewResponseSpec;
import static specs.review.DeleteReviewSpec.successfulDeleteReviewResponseSpec;
import static specs.review.DeleteReviewSpec.unauthorizedDeleteReviewResponseSpec;
import static specs.review.GetReviewSpec.getReviewNotFoundResponseSpec;
import static specs.review.GetReviewSpec.successfulGetReviewResponseSpec;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DeleteReviewTests extends TestBase {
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
    @DisplayName("Удаление отзыва — позитивные сценарии")
    class Positive {

        @Test
        @DisplayName("Автор может удалить свой отзыв")
        void authorCanDelete() {
            api.reviews.deleteReview(authorToken, created.getId())
                    .then().spec(successfulDeleteReviewResponseSpec);
            api.reviews.getReviewById(authorToken, created.getId())
                    .then().spec(getReviewNotFoundResponseSpec);
        }
    }

    @Nested
    @DisplayName("Удаление отзыва — негативные сценарии")
    class Negative {

        @Test
        @DisplayName("Владелец клуба не может удалить отзыв другого автора")
        void clubOwnerCannotDelete() {
            api.reviews.deleteReview(ownerToken, created.getId())
                    .then().spec(forbiddenDeleteReviewResponseSpec);

            ReviewResponseModel saved = api.reviews.getReviewById(authorToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }

        @Test
        @DisplayName("Другой пользователь не может удалить отзыв другого автора")
        void readerCannotDelete() {
            api.reviews.deleteReview(readerToken, created.getId())
                    .then().spec(forbiddenDeleteReviewResponseSpec);

            ReviewResponseModel saved = api.reviews.getReviewById(authorToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }

        @Test
        @DisplayName("Гость не может удалить отзыв другого автора")
        void guestCannotDelete() {
            api.reviews.deleteReviewWithoutAuth(created.getId())
                    .then().spec(unauthorizedDeleteReviewResponseSpec);

            ReviewResponseModel saved = api.reviews.getReviewById(authorToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }

        @Test
        @DisplayName("Несуществующий отзыв возвращает 404")
        void missingReview() {
            api.reviews.deleteReview(authorToken, 0)
                    .then().spec(deleteReviewNotFoundResponseSpec);
        }
    }
}
