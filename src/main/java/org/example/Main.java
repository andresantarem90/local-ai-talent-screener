package org.example;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import dev.langchain4j.model.ollama.OllamaChatModel;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Main {
    private static OllamaChatModel model;

    public static void main(String[] args) throws Exception {
        System.out.println("--- Launching Native AI Web Server ---");

        // 1. Initialize your local AI model pointing to your GTX 1650 engine
        model = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("qwen2.5:3b")
                .temperature(0.4)
                .build();

        // 2. Start native Java HttpServer on port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Route for handling web page UI
        server.createContext("/", new StaticFileHandler());
        // Route for handling the AI process
        // Change this line (Line 31) from "/analyze/" to "/analyze"
        server.createContext("/analyze", new AnalyzeHandler());


        server.setExecutor(null);
        server.start();

        System.out.println("\nSUCCESS: Go to http://localhost:8080 in your browser!");
    }

    // Handler to serve index.html and style.css files automatically
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            InputStream is = getClass().getResourceAsStream("/public" + path);
            if (is == null) {
                exchange.sendResponseHeaders(404, 0);
                exchange.close();
                return;
            }

            byte[] response = is.readAllBytes();
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }
    }

    // Updated Handler to process text streams flawlessly
    static class AnalyzeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, 0);
                exchange.close();
                return;
            }

            // 1. Read raw text input from the HTML stream safely
            InputStream is = exchange.getRequestBody();
            String rawBody = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            // 2. Parse form params manually and safely handle spaces and returns
            Map<String, String> params = new HashMap<>();
            String[] pairs = rawBody.split("&");
            for (String pair : pairs) {
                int idx = pair.indexOf("=");
                if (idx > 0) {
                    String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                    String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                    params.put(key, value);
                }
            }

            String jobDescription = params.getOrDefault("jobDescription", "Missing Job Description");
            String candidateCv = params.getOrDefault("candidateCv", "Missing CV Data");

            // 3. Prompt Engineering Architecture
            String evaluationPrompt =
                    "Act as a professional technical recruiter. Analyze the following Candidate Resume against the provided Job Description.\n\n" +
                            "=== JOB DESCRIPTION ===\n" + jobDescription + "\n\n" +
                            "=== CANDIDATE RESUME ===\n" + candidateCv + "\n\n" +
                            "Provide your evaluation using clear HTML tags for headings and bullet points (<p>, <h3>, <ul>, <li>). Follow this structure:\n" +
                            "1. FIT SCORE: Give an overall percentage match match out of 100% with a short 1-sentence reason.\n" +
                            "2. PROS: Highlight 3 strong technical skills or experiences that perfectly align.\n" +
                            "3. CONS: Highlight missing technologies, skills, or experience gaps.";

            System.out.println("Processing screening analysis on GPU via local Qwen model...");

            String aiResult;
            try {
                // 4. Run the instruction through your graphics card
                aiResult = model.generate(evaluationPrompt);
            } catch (Exception e) {
                System.out.println("AI Generation Error: " + e.getMessage());
                aiResult = "<h3>Error running local AI model</h3><p>Ensure Ollama is active with qwen2.5:3b loaded.</p>";
            }

            // 5. Send formatted text back to browser view container
            byte[] responseBytes = aiResult.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(responseBytes);
            os.close();
        }
    }
    }