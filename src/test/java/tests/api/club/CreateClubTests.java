package tests.api.club;

import models.club.ClubResponseModel;
import models.club.CreateClubBodyModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import tests.TestBase;

import java.util.stream.Stream;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static specs.club.CreateClubSpec.invalidCreateClubResponseSpec;
import static specs.club.CreateClubSpec.successfulCreateClubResponseSpec;
import static specs.club.CreateClubSpec.unauthorizedCreateClubResponseSpec;
import static testdata.TestData.REGISTRATION_BLANK_ERROR;
import static testdata.TestData.REGISTRATION_REQUIRED_ERROR;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CreateClubTests extends TestBase {

    private Integer ownerId;
    private String accessToken;

    @BeforeAll
    void registerOwner() {
        String username = dataGenerator.generateLogin();
        String password = dataGenerator.generatePassword();
        ownerId = api.users.register(username, password).getId();
        accessToken = api.auth.login(username, password).getAccess();
    }

    @Nested
    @DisplayName("Создание клуба — позитивные сценарии")
    class Positive {

        @Test
        @DisplayName("Создатель получает клуб с указанными данными книги")
        void successfulCreateClubTest() {
            CreateClubBodyModel data = dataGenerator.generateClubData();
            ClubResponseModel club = api.clubs.createClub(accessToken, data)
                    .then().spec(successfulCreateClubResponseSpec)
                    .extract().as(ClubResponseModel.class);

            step("Проверить владельца, данные книги и отсутствие отзывов в новом клубе", () -> {
                assertThat(club.getId()).isPositive();
                assertThat(club.getOwner()).isEqualTo(ownerId);
                assertThat(club.getBookTitle()).isEqualTo(data.getBookTitle());
                assertThat(club.getBookAuthors()).isEqualTo(data.getBookAuthors());
                assertThat(club.getPublicationYear()).isEqualTo(data.getPublicationYear());
                assertThat(club.getDescription()).isEqualTo(data.getDescription());
                assertThat(club.getTelegramChatLink()).isEqualTo(data.getTelegramChatLink());
                assertThat(club.getReviews()).isEmpty();
            });
        }
    }

    @Nested
    @DisplayName("Создание клуба — негативные сценарии")
    class Negative {

        static Stream<Arguments> invalidTitles() {
            return Stream.of(
                    Arguments.of("Отсутствует название", null, REGISTRATION_REQUIRED_ERROR),
                    Arguments.of("Пустое название", "", REGISTRATION_BLANK_ERROR)
            );
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("invalidTitles")
        @DisplayName("Для создания клуба требуется название книги")
        void invalidBookTitleTest(String scenario, String title, String expectedError) {
            CreateClubBodyModel data = dataGenerator.generateClubData();
            data.setBookTitle(title);
            api.clubs.createClub(accessToken, data)
                    .then().spec(invalidCreateClubResponseSpec)
                    .body("bookTitle", contains(expectedError));
        }

        @Test
        @DisplayName("Создание клуба без авторизации запрещено")
        void unauthorizedCreateClubTest() {
            api.clubs.createClubWithoutAuth(dataGenerator.generateClubData())
                    .then().spec(unauthorizedCreateClubResponseSpec);
        }
    }
}
