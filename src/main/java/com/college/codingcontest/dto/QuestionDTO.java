package com.college.codingcontest.dto;

import com.college.codingcontest.entity.Question;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionDTO {
    
    private Long id;
    private String title;
    private Question.Difficulty difficulty;
    private String description;
    private String inputFormat;
    private String outputFormat;
    private String constraints;
    private String examples;
    private String explanation;
    private Integer positiveMarks;
    private Integer negativeMarks;
    private Integer timeLimitSeconds;
    private Integer memoryLimitMb;
    private Integer questionOrder;
    private boolean solved;
}
