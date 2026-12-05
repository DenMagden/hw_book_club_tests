package tests;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import steps.AuthSteps;
import testdata.DataGenerator;

public class TestBase {

    public final DataGenerator dataGenerator = new DataGenerator();
    public final AuthSteps authSteps = new AuthSteps();

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = "https://book-club.qa.guru";
    }
}
