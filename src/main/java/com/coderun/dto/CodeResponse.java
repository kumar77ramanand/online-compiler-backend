package com.coderun.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CodeResponse {

    private String output;         // stdout ya stderr
    private String executionTime;  // "0.84s"
    private String memoryUsed;     // "32MB"
    private String status;         // "success" ya "error"
}