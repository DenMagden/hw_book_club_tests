package tests;

import api.ApiClient;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import testdata.DataGenerator;

public class TestBase {

    protected static final ApiClient api = new ApiClient();
    public final DataGenerator dataGenerator = new DataGenerator();

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = "https://book-club.qa.guru";
    }
}
