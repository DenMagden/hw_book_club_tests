package testdata;

public class TestData {

    public static final String LOGIN_TOKEN_PREFIX = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
    public static final String LOGIN_WRONG_CREDENTIALS_ERROR = "Invalid username or password.";
    public static final String LOGOUT_INVALID_TOKEN_ERROR = "Token is invalid";
    public static final String LOGOUT_INVALID_TOKEN_CODE = "token_not_valid";
    public static final String REGISTRATION_REQUIRED_ERROR = "This field is required.";
    public static final String REGISTRATION_BLANK_ERROR = "This field may not be blank.";
    public static final String INVALID_EMAIL_ERROR = "Enter a valid email address.";
    public static final String INVALID_USERNAME_ERROR =
            "Enter a valid username. This value may contain only letters, numbers, and @/./+/-/_ characters.";
    public static final String REGISTRATION_IP_REGEXP =
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}"
                    + "(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$";
}
