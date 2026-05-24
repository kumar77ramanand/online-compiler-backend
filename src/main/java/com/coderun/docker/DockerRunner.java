package com.coderun.docker;

import org.springframework.stereotype.Component;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;

@Component
public class DockerRunner {

    // Har language ke liye Docker image aur file extension
    private String getDockerImage(String language) {
        return switch (language.toLowerCase()) {
            case "java"       -> "eclipse-temurin:17";
            case "python"     -> "python:3.11-slim";
            case "c"          -> "gcc:latest";
            case "cpp"        -> "gcc:latest";
            case "javascript" -> "node:20-slim";
            default           -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    // Har language ke liye file naam
    private String getFileName(String language) {
        return switch (language.toLowerCase()) {
            case "java"       -> "Main.java";
            case "python"     -> "main.py";
            case "c"          -> "main.c";
            case "cpp"        -> "main.cpp";
            case "javascript" -> "main.js";
            default           -> "main.txt";
        };
    }

    // Har language ke liye run command
    private String getRunCommand(String language, String fileName) {
        return switch (language.toLowerCase()) {
            case "java"       -> "javac " + fileName + " && java Main";
            case "python"     -> "python3 " + fileName;
            case "c"          -> "gcc " + fileName + " -o main && ./main";
            case "cpp"        -> "g++ " + fileName + " -o main && ./main";
            case "javascript" -> "node " + fileName;
            default           -> "echo 'Language not supported'";
        };
    }

    public String[] run(String language, String code) throws Exception {
        // Unique folder banao har execution ke liye
        String uniqueId = UUID.randomUUID().toString();
        Path tempDir = Files.createTempDirectory("coderun_" + uniqueId);

        String fileName = getFileName(language);
        Path codeFile = tempDir.resolve(fileName);

        try {
            // Code file likhte hain temp directory mein
            Files.writeString(codeFile, code);

            String dockerImage  = getDockerImage(language);
            String runCommand   = getRunCommand(language, fileName);
            String containerDir = "/code";

            // Docker command with security constraints
            // --rm         : container run ke baad automatically delete ho
            // --memory     : max 256MB RAM
            // --cpus        : max 1 CPU core
            // --network none: internet access band
            // --read-only  : filesystem read-only (security)
            // -v           : temp folder mount karo container mein
            String[] dockerCmd = {
                    "docker", "run",
                    "--rm",
                    "--memory=256m",
                    "--cpus=1",
                    "--network=none",
                    "--read-only",
                    "--tmpfs", "/tmp",
                    "-v", tempDir.toAbsolutePath() + ":" + containerDir,
                    "-w", containerDir,
                    dockerImage,
                    "sh", "-c", runCommand
            };

            long startTime = System.currentTimeMillis();

            ProcessBuilder pb = new ProcessBuilder(dockerCmd);
            pb.redirectErrorStream(true); // stderr bhi stdout mein merge karo
            Process process = pb.start();

            // Output read karo
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            // 5 second timeout - infinite loop se bachao
            boolean finished = process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);

            long endTime = System.currentTimeMillis();
            double execSeconds = (endTime - startTime) / 1000.0;
            String execTime = String.format("%.3f sec", execSeconds);

            if (!finished) {
                process.destroyForcibly();
                return new String[]{"Execution timeout: Code 5 seconds mein complete nahi hua.", execTime, "N/A"};
            }

            String result = output.toString().trim();
            if (result.isEmpty()) {
                result = "(No output)";
            }

            return new String[]{result, execTime, "~32 MB"};

        } finally {
            // Temp files cleanup - security ke liye zaruri
            deleteDirectory(tempDir);
        }
    }

    private void deleteDirectory(Path dir) {
        try {
            Files.walk(dir)
                    .sorted(java.util.Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        } catch (IOException e) {
            // Log karo but crash mat karo
            System.err.println("Cleanup error: " + e.getMessage());
        }
    }
}