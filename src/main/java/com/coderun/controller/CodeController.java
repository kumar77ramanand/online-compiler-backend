package com.coderun.controller;

import com.coderun.dto.CodeRequest;
import com.coderun.dto.CodeResponse;
import com.coderun.service.CodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CodeController {

    private final CodeService codeService;

    // Main endpoint - Angular yahan request bhejega
    @PostMapping("/run")
    public ResponseEntity<CodeResponse> runCode(@RequestBody CodeRequest request) {
        System.out.println("API HIT");
        CodeResponse response = codeService.executeCode(request);
        return ResponseEntity.ok(response);
    }

    // Health check - server chal raha hai ya nahi
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Server is running!");
    }
}