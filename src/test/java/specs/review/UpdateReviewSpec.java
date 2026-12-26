package specs.review;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class UpdateReviewSpec {
    public static final ResponseSpecification successfulUpdateReviewResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(200)
            .expectBody(matchesJsonSchemaInClasspath("schemas/review/review_response_schema.json"))
            .build();

    public static final ResponseSpecification invalidUpdateReviewResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(400)
            .expectBody(matchesJsonSchemaInClasspath("schemas/user/field_error_response_schema.json"))
            .build();

    public static final ResponseSpecification unauthorizedUpdateReviewResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(401)
            .expectBody(matchesJsonSchemaInClasspath("schemas/review/detail_error_response_schema.json"))
            .build();

    public static final ResponseSpecification forbiddenUpdateReviewResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(403)
            .expectBody(matchesJsonSchemaInClasspath("schemas/review/detail_error_response_schema.json"))
            .build();

    public static final ResponseSpecification updateReviewNotFoundResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(404)
            .expectBody(matchesJsonSchemaInClasspath("schemas/review/detail_error_response_schema.json"))
            .build();
}
