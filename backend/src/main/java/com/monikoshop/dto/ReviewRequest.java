package com.monikoshop.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotNull(message = "امتیاز را انتخاب کنید")
    @Min(value = 1, message = "امتیاز باید بین ۱ تا ۵ باشد")
    @Max(value = 5, message = "امتیاز باید بین ۱ تا ۵ باشد")
    private Integer rating;

    @Size(max = 120, message = "عنوان نظر حداکثر ۱۲۰ کاراکتر است")
    private String title;

    @NotBlank(message = "متن نظر را بنویسید")
    @Size(min = 10, max = 2000, message = "متن نظر باید بین ۱۰ تا ۲۰۰۰ کاراکتر باشد")
    private String body;
}
