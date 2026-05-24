package com.coderun.dto;

import lombok.Data;

@Data
public class CodeRequest {

    private String language;  // "java", "python", "c", "cpp", "javascript"
    private String code;      // User ka likha hua code
}