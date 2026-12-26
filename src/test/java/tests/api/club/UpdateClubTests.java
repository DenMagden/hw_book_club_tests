package tests.api.club;

import models.club.ClubResponseModel;
import models.club.UpdateClubBodyModel;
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
import static specs.club.GetClubSpec.successfulGetClubResponseSpec;
import static specs.club.UpdateClubSpec.invalidUpdateClubResponseSpec;
import static specs.club.UpdateClubSpec.successfulUpdateClubResponseSpec;
import static specs.club.UpdateClubSpec.unauthorizedUpdateClubResponseSpec;
import static specs.club.UpdateClubSpec.updateClubNotFoundResponseSpec;
import static testdata.TestData.REGISTRATION_BLANK_ERROR;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UpdateClubTests extends TestBase {
    private String accessToken;
    private ClubResponseModel created;

    @BeforeAll
    void createTestClub() {
        String username = dataGenerator.generateLogin();
        String password = dataGenerator.generatePassword();
        api.users.register(username, password);
        accessToken = api.auth.login(username, password).getAccess();
        created = api.clubs.createClub(accessToken, dataGenerator.generateClubData())
                .then().spec(successfulCreateClubResponseSpec)
                .extract().as(ClubResponseModel.class);
    }

    @Nested
    @DisplayName("Изменение клуба — позитивные сценарии")
    class Positive {
        @Test
        @DisplayName("Владелец изменяет данные книги, и изменения сохраняются")
        void updateClubTest() {
            UpdateClubBodyModel data = dataGenerator.generateUpdateClubData();
            ClubResponseModel updated = api.clubs.updateClub(accessToken, created.getId(), data)
                    .then().spec(successfulUpdateClubResponseSpec)
                    .extract().as(ClubResponseModel.class);

            step("Проверить ID клуба, владельца и новые данные книги", () -> {
                assertThat(updated.getId()).isEqualTo(created.getId());
                assertThat(updated.getOwner()).isEqualTo(created.getOwner());
                assertThat(updated.getBookTitle()).isEqualTo(data.getBookTitle());
                assertThat(updated.getBookAuthors()).isEqualTo(data.getBookAuthors());
                assertThat(updated.getPublicationYear()).isEqualTo(data.getPublicationYear());
                assertThat(updated.getDescription()).isEqualTo(data.getDescription());
                assertThat(updated.getTelegramChatLink()).isEqualTo(data.getTelegramChatLink());
            });

            ClubResponseModel saved = api.clubs.getClubById(accessToken, created.getId())
                    .then().spec(successfulGetClubResponseSpec)
                    .extract().as(ClubResponseModel.class);
            assertThat(saved).usingRecursiveComparison().isEqualTo(updated);
        }
    }

    @Nested
    @DisplayName("Изменение клуба — негативные сценарии")
    class Negative {
        @Test
        @DisplayName("Пустое название книги отклоняется")
        void blankBookTitleTest() {
            UpdateClubBodyModel data = dataGenerator.generateUpdateClubData();
            data.setBookTitle("");
            api.clubs.updateClub(accessToken, created.getId(), data)
                    .then().spec(invalidUpdateClubResponseSpec)
                    .body("bookTitle", contains(REGISTRATION_BLANK_ERROR));
        }

        @Test
        @DisplayName("Изменение клуба без авторизации запрещено")
        void unauthorizedUpdateClubTest() {
            api.clubs.updateClubWithoutAuth(created.getId(), dataGenerator.generateUpdateClubData())
                    .then().spec(unauthorizedUpdateClubResponseSpec);
        }

        @Test
        @DisplayName("Изменение несуществующего клуба возвращает 404")
        void missingClubTest() {
            api.clubs.updateClub(accessToken, 0, dataGenerator.generateUpdateClubData())
                    .then().spec(updateClubNotFoundResponseSpec);
        }
    }
}
