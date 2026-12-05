package testdata;

import net.datafaker.Faker;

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
}
