package testdata;

import models.club.CreateClubBodyModel;
import models.club.UpdateClubBodyModel;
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
}
