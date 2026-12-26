package tests.api.club;

import models.club.ClubResponseModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import tests.TestBase;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.club.CreateClubSpec.successfulCreateClubResponseSpec;
import static specs.club.GetClubSpec.clubNotFoundResponseSpec;
import static specs.club.GetClubSpec.successfulGetClubResponseSpec;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GetClubTests extends TestBase {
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
    @DisplayName("Получение клуба — позитивные сценарии")
    class Positive {
        @Test
        @DisplayName("Получение созданного книжного клуба по ID")
        void getClubByIdTest() {
            ClubResponseModel actual = api.clubs.getClubById(accessToken, created.getId())
                    .then().spec(successfulGetClubResponseSpec)
                    .extract().as(ClubResponseModel.class);

            step("Проверить, что GET вернул созданный клуб со всеми его полями", () -> {
                assertThat(actual).usingRecursiveComparison().isEqualTo(created);
            });
        }

        @Test
        @DisplayName("Получение существующего клуба по ID без авторизации")
        void getClubByIdWithoutAuthTest() {
            ClubResponseModel actual = api.clubs.getClubByIdWithoutAuth(created.getId())
                    .then().spec(successfulGetClubResponseSpec)
                    .extract().as(ClubResponseModel.class);

            assertThat(actual).usingRecursiveComparison().isEqualTo(created);
        }
    }

    @Nested
    @DisplayName("Получение клуба — негативные сценарии")
    class Negative {
        @Test
        @DisplayName("Клуб с ID 0 не найден")
        void missingClubTest() {
            api.clubs.getClubById(accessToken, 0)
                    .then().spec(clubNotFoundResponseSpec);
        }
    }
}
