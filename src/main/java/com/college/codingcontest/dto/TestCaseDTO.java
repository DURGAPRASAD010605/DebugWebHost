package com.college.codingcontest.dto;

import com.college.codingcontest.entity.TestCase;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestCaseDTO {
    
    private Long id;
    private String inputData;
    private String expectedOutput;
    private TestCase.Visibility visibility;
}
