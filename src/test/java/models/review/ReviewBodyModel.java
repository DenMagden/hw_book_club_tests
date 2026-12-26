package models.review;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReviewBodyModel {
    private Integer club;
    private String review;
    private Integer assessment;
    private Integer readPages;
}
