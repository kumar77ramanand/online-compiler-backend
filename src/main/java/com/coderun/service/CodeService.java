package com.coderun.service;

import com.coderun.docker.DockerRunner;
import com.coderun.dto.CodeRequest;
import com.coderun.dto.CodeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CodeService {

    private final DockerRunner dockerRunner;

    public CodeResponse executeCode(CodeRequest request) {
        // Basic validation
        if (request.getCode() == null || request.getCode().isBlank()) {
            return new CodeResponse("Code empty hai. Kuch likho!", "0s", "0 MB", "error");
        }

        if (request.getLanguage() == null || request.getLanguage().isBlank()) {
            return new CodeResponse("Language select karo.", "0s", "0 MB", "error");
        }

        // Code 10000 characters se zyada nahi hona chahiye
        if (request.getCode().length() > 10000) {
            return new CodeResponse("Code too large. Max 10,000 characters.", "0s", "0 MB", "error");
        }

        try {
            String[] result = dockerRunner.run(
                    request.getLanguage(),
                    request.getCode()
            );
            return new CodeResponse(result[0], result[1], result[2], "success");

        } catch (IllegalArgumentException e) {
            return new CodeResponse("Language support nahi hai: " + request.getLanguage(),
                    "0s", "0 MB", "error");

        } catch (Exception e) {
            return new CodeResponse("Server error: " + e.getMessage(),
                    "0s", "0 MB", "error");
        }
    }
}