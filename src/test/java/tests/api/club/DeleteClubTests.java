package tests.api.club;

import models.club.ClubResponseModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import tests.TestBase;

import static org.hamcrest.Matchers.equalTo;
import static specs.club.CreateClubSpec.successfulCreateClubResponseSpec;
import static specs.club.DeleteClubSpec.deleteClubNotFoundResponseSpec;
import static specs.club.DeleteClubSpec.successfulDeleteClubResponseSpec;
import static specs.club.DeleteClubSpec.unauthorizedDeleteClubResponseSpec;
import static specs.club.GetClubSpec.clubNotFoundResponseSpec;
import static specs.club.GetClubSpec.successfulGetClubResponseSpec;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DeleteClubTests extends TestBase {
    private String accessToken;

    @BeforeAll
    void registerOwner() {
        String username = dataGenerator.generateLogin();
        String password = dataGenerator.generatePassword();
        api.users.register(username, password);
        accessToken = api.auth.login(username, password).getAccess();
    }

    private int createClub() {
        return api.clubs.createClub(accessToken, dataGenerator.generateClubData())
                .then().spec(successfulCreateClubResponseSpec)
                .extract().as(ClubResponseModel.class).getId();
    }

    @Nested
    @DisplayName("Удаление клуба — позитивные сценарии")
    class Positive {
        @Test
        @DisplayName("Владелец удаляет клуб, и клуб больше не доступен по ID")
        void deleteClubTest() {
            int id = createClub();
            api.clubs.deleteClub(accessToken, id)
                    .then().spec(successfulDeleteClubResponseSpec);
            api.clubs.getClubById(accessToken, id)
                    .then().spec(clubNotFoundResponseSpec);
        }
    }

    @Nested
    @DisplayName("Удаление клуба — негативные сценарии")
    class Negative {
        @Test
        @DisplayName("Повторное удаление клуба возвращает 404")
        void deleteMissingClubTest() {
            int id = createClub();
            api.clubs.deleteClub(accessToken, id)
                    .then().spec(successfulDeleteClubResponseSpec);
            api.clubs.deleteClub(accessToken, id)
                    .then().spec(deleteClubNotFoundResponseSpec);
        }

        @Test
        @DisplayName("После попытки удаления без авторизации клуб остаётся доступен")
        void unauthorizedDeleteClubTest() {
            int id = createClub();
            api.clubs.deleteClubWithoutAuth(id)
                    .then().spec(unauthorizedDeleteClubResponseSpec);
            api.clubs.getClubById(accessToken, id)
                    .then().spec(successfulGetClubResponseSpec)
                    .body("id", equalTo(id));
        }
    }
}
