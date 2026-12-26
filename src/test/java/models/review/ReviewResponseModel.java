package models.review;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReviewResponseModel {
    private Integer id;
    private Integer club;
    private User user;
    private String review;
    private Integer assessment;
    private Integer readPages;
    private String created;
    private String modified;

    @Data
    public static class User {
        private Integer id;
        private String username;
    }
}
