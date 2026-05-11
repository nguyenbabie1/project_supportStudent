package com.example.projectjavawed.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class LecturerEvaluationForm {

    @NotNull(message = "Vui lòng chọn điểm đánh giá (1–5 sao)")
    @Min(value = 1, message = "Điểm đánh giá tối thiểu là 1")
    @Max(value = 5, message = "Điểm đánh giá tối đa là 5")
    private Integer rating;

    @Size(max = 10000, message = "Đánh giá năng lực không được quá 10.000 ký tự")
    private String evaluation;

    @Size(max = 10000, message = "Nhận xét không được quá 10.000 ký tự")
    private String lecturerComment;

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getEvaluation() {
        return evaluation;
    }

    public void setEvaluation(String evaluation) {
        this.evaluation = evaluation;
    }

    public String getLecturerComment() {
        return lecturerComment;
    }

    public void setLecturerComment(String lecturerComment) {
        this.lecturerComment = lecturerComment;
    }
}

