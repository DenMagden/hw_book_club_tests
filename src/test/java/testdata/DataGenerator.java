package testdata;

import models.club.CreateClubBodyModel;
import models.club.UpdateClubBodyModel;
import models.review.CreateReviewBodyModel;
import net.datafaker.Faker;

import java.time.Year;
import java.util.UUID;

public class DataGenerator {

    private final Faker faker = new Faker();

    public String generateLogin() {
        return faker.credentials().username();
    }

    public String generatePassword() {
        return faker.credentials().password(5, 15);
    }

    public String generateFirstName() {
        return faker.name().firstName();
    }

    public String generateLastName() {
        return faker.name().lastName();
    }

    public String generateEmail() {
        return faker.internet().emailAddress();
    }

    public int generateRandomAssessment() {
        return faker.number().numberBetween(1, 6);
    }

    public int generateReadPages() {
        return faker.number().numberBetween(0, 2147483647);
    }

    public String getRandomReview() {
        return faker.options().option(
                "An amazing book with an engaging plot!",
                "Great characters and an unexpected ending.",
                "Not my favorite, but worth reading.",
                "Perfect choice for a book club discussion.",
                "The story was a bit slow but interesting.",
                "I would definitely recommend this book."
        );
    }

    public CreateClubBodyModel generateClubData() {
        CreateClubBodyModel data = new CreateClubBodyModel();
        String clubId = UUID.randomUUID().toString();
        data.setBookTitle(faker.book().title() + " " + clubId);
        data.setBookAuthors(faker.book().author());
        data.setPublicationYear(faker.number().numberBetween(1900, Year.now().getValue() + 1));
        data.setDescription(faker.lorem().sentence());
        data.setTelegramChatLink("https://t.me/readers_" + clubId.substring(0, 8));
        return data;
    }

    public UpdateClubBodyModel generateUpdateClubData() {
        UpdateClubBodyModel data = new UpdateClubBodyModel();
        String clubId = UUID.randomUUID().toString();
        data.setBookTitle(faker.book().title() + " " + clubId);
        data.setBookAuthors(faker.book().author());
        data.setPublicationYear(faker.number().numberBetween(1900, Year.now().getValue() + 1));
        data.setDescription(faker.lorem().sentence());
        data.setTelegramChatLink("https://t.me/readers_" + clubId.substring(0, 8));
        return data;
    }

    public CreateReviewBodyModel generateReviewData(Integer club) {
        CreateReviewBodyModel data = new CreateReviewBodyModel();
        data.setClub(club);
        data.setReview(getRandomReview());
        data.setAssessment(generateRandomAssessment());
        data.setReadPages(generateReadPages());
        return data;
    }
}
