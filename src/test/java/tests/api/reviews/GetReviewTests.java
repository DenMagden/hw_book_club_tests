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
import static specs.review.GetReviewSpec.getReviewNotFoundResponseSpec;
import static specs.review.GetReviewSpec.successfulGetReviewResponseSpec;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GetReviewTests extends TestBase {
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
    @DisplayName("Получение отзыва — позитивные сценарии")
    class Positive {

        @Test
        @DisplayName("Автор может прочитать отзыв")
        void authorCanRead() {
            ReviewResponseModel saved = api.reviews.getReviewById(authorToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }

        @Test
        @DisplayName("Владелец клуба может прочитать отзыв")
        void ownerCanRead() {
            ReviewResponseModel saved = api.reviews.getReviewById(ownerToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }

        @Test
        @DisplayName("Другой пользователь может прочитать отзыв")
        void readerCanRead() {
            ReviewResponseModel saved = api.reviews.getReviewById(readerToken, created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }

        @Test
        @DisplayName("Гость может прочитать отзыв")
        void guestCanRead() {
            ReviewResponseModel saved = api.reviews.getReviewByIdWithoutAuth(created.getId())
                    .then().spec(successfulGetReviewResponseSpec)
                    .extract().as(ReviewResponseModel.class);
            assertThat(saved).isEqualTo(created);
        }
    }

    @Nested
    @DisplayName("Получение отзыва — негативные сценарии")
    class Negative {

        @Test
        @DisplayName("Несуществующий отзыв возвращает 404")
        void missingReview() {
            api.reviews.getReviewById(authorToken, 0)
                    .then().spec(getReviewNotFoundResponseSpec);
        }
    }
}
