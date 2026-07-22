package com.college.codingcontest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LanguageSelectionRequest {
    
    @NotBlank(message = "Language is required")
    @Pattern(regexp = "C|JAVA|PYTHON", message = "Language must be C, JAVA, or PYTHON")
    private String language;
}
