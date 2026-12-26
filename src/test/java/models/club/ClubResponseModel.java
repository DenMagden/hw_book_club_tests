package models.club;

import lombok.Data;

import java.util.List;

@Data
public class ClubResponseModel {
    private Integer id;
    private String bookTitle;
    private String bookAuthors;
    private Integer publicationYear;
    private String description;
    private String telegramChatLink;
    private Integer owner;
    private List<Integer> members;
    private List<Review> reviews;
    private String created;
    private String modified;

    @Data
    public static class Review {
        private Integer id;
        private Integer club;
        private User user;
        private String review;
        private Integer assessment;
        private Integer readPages;
        private String created;
        private String modified;
    }

    @Data
    public static class User {
        private Integer id;
        private String username;
    }
}
