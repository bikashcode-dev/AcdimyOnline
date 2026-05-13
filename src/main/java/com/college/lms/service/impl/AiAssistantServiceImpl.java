package com.college.lms.service.impl;

import com.college.lms.dto.request.AiAssistRequest;
import com.college.lms.dto.response.AiAssistResponse;
import com.college.lms.service.AiAssistantService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Locale;
import java.util.List;
import java.util.Map;

@Service
public class AiAssistantServiceImpl implements AiAssistantService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${ai.provider.api-url:}")
    private String aiApiUrl;

    @Value("${ai.provider.api-key:}")
    private String aiApiKey;

    @Value("${ai.provider.model:gpt-4o-mini}")
    private String aiModel;

    @Value("${openrouter.api-url:https://openrouter.ai/api/v1/chat/completions}")
    private String openRouterApiUrl;

    @Value("${openrouter.api-key:}")
    private String openRouterApiKey;

    @Value("${openrouter.model:openai/gpt-4o-mini}")
    private String openRouterModel;

    @Value("${openrouter.site-url:}")
    private String openRouterSiteUrl;

    @Value("${openrouter.app-name:EduFlow LMS}")
    private String openRouterAppName;

    @Override
    public AiAssistResponse assist(AiAssistRequest request) {
        String mode = normalize(request.getMode());
        if ("STUDY_CHAT".equals(mode)) {
            AiAssistResponse externalResponse = tryExternalAi(request);
            if (externalResponse != null) {
                return externalResponse;
            }
        }

        return switch (mode) {
            case "STUDY_CHAT" -> buildStudyReply(request);
            case "FORM_DRAFT" -> buildFormDraft(request);
            case "FIELD_ASSIST" -> buildFieldDraft(request);
            default -> AiAssistResponse.builder()
                    .reply("I am here to help politely. Please give me a clearer study or writing instruction.")
                    .build();
        };
    }

    private AiAssistResponse tryExternalAi(AiAssistRequest request) {
        String apiUrl = firstPresent(openRouterApiUrl, aiApiUrl);
        String apiKey = firstPresent(openRouterApiKey, aiApiKey);
        String model = firstPresent(openRouterModel, aiModel, "openai/gpt-4o-mini");

        if (isBlank(apiUrl) || isBlank(apiKey)) {
            return null;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            if (!isBlank(openRouterSiteUrl)) {
                headers.set("HTTP-Referer", openRouterSiteUrl);
            }
            if (!isBlank(openRouterAppName)) {
                headers.set("X-Title", openRouterAppName);
            }

            String systemPrompt = "You are a polite LMS study assistant. Keep answers clear, practical, and student-friendly. Format every answer with a short heading, bullet points, and line breaks. Do not return one long paragraph.";
            String userPrompt = "Mode: " + defaultValue(request.getMode(), "STUDY_CHAT")
                    + "\nTopic: " + defaultValue(request.getTopic(), "general study")
                    + "\nAudience: " + defaultValue(request.getAudience(), "STUDENT")
                    + "\nRequest: " + cleanPrompt(request.getPrompt())
                    + "\nFormat: Use this exact style when possible:\n"
                    + "## Short Title\n"
                    + "- Key point: explanation\n"
                    + "- Key point: explanation\n"
                    + "### Steps\n"
                    + "1. First step\n"
                    + "2. Second step";

            Map<String, Object> body = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    )
            );

            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    JsonNode.class
            );

            String reply = extractReply(response.getBody());
            if (isBlank(reply)) {
                return null;
            }

            return AiAssistResponse.builder()
                    .reply(reply)
                    .suggestedText(reply)
                    .build();
        } catch (Exception ignored) {
            return null;
        }
    }

    private String extractReply(JsonNode body) {
        if (body == null) {
            return null;
        }

        JsonNode chatContent = body.path("choices").path(0).path("message").path("content");
        if (!chatContent.isMissingNode() && !chatContent.asText().isBlank()) {
            return chatContent.asText();
        }

        JsonNode outputText = body.path("output_text");
        if (!outputText.isMissingNode() && !outputText.asText().isBlank()) {
            return outputText.asText();
        }

        return null;
    }

    private AiAssistResponse buildStudyReply(AiAssistRequest request) {
        String prompt = cleanPrompt(request.getPrompt());
        String topic = defaultValue(request.getTopic(), "study");
        String answer;

        String lower = prompt.toLowerCase(Locale.ROOT);
        if (lower.contains("java")) {
            answer = "## Java Study Guide\n- Meaning: Java is an object-oriented programming language used to build secure and scalable applications.\n- Core topics: classes, objects, methods, inheritance, polymorphism, exception handling, collections, JDBC, and Spring basics.\n- Practice plan: study one concept at a time, write small programs, and revise syntax with examples.\n### Next Step\nAsk for Java notes, interview questions, or a simple explanation of one topic.";
        } else if (lower.contains("react")) {
            answer = "## React Study Guide\n- Meaning: React is a frontend library for reusable user interfaces.\n- Core topics: components, props, state, events, conditional rendering, forms, hooks, and routing.\n- Practice plan: build small pages first, then combine them into dashboards, forms, and data views.\n### Next Step\nAsk for hooks, component flow, or routing examples.";
        } else if (lower.contains("spring")) {
            answer = "## Spring Boot Study Guide\n- Meaning: Spring Boot helps build backend applications quickly.\n- Core topics: annotations, dependency injection, REST controllers, services, repositories, validation, and database integration.\n- Request flow: controller receives the request, service handles business logic, repository talks to the database.\n### Next Step\nPractice CRUD APIs, then move to authentication, error handling, and deployment.";
        } else if (lower.contains("database") || lower.contains("mysql") || lower.contains("sql")) {
            answer = "## Database Study Guide\n- Basics: tables, rows, columns, primary keys, and foreign keys.\n- SQL operations: SELECT, INSERT, UPDATE, DELETE, JOIN, GROUP BY, and constraints.\n- Project link: understand how backend entities connect to relational tables.\n### Practice\nWrite queries on a small LMS schema to learn faster.";
        } else {
            answer = "## Study Plan For " + topic + "\n- Break it down: divide the topic into small concepts.\n- Understand first: read the theory and write a short note in your own words.\n- Practice: solve one small practical example.\n- Revise: ask questions and check weak points.\n### Focus Areas\nDefinitions, workflow, real use case, and one demo example.";
        }

        return AiAssistResponse.builder()
                .reply(answer)
                .suggestedText(answer)
                .build();
    }

    private AiAssistResponse buildFormDraft(AiAssistRequest request) {
        String topic = capitalizeWords(defaultValue(request.getTopic(), "course"));
        String prompt = cleanPrompt(request.getPrompt());
        String baseTitle = buildTitle(topic, prompt, request.getCurrentTitle());
        String baseDescription = buildDescription(topic, prompt, baseTitle, request.getCurrentDescription());

        return AiAssistResponse.builder()
                .reply("I prepared a polished draft for your " + topic.toLowerCase(Locale.ROOT) + " form. You can apply it directly or edit it further.")
                .suggestedTitle(baseTitle)
                .suggestedDescription(baseDescription)
                .build();
    }

    private AiAssistResponse buildFieldDraft(AiAssistRequest request) {
        String target = normalize(defaultValue(request.getTarget(), "text"));
        String topic = capitalizeWords(defaultValue(request.getTopic(), "content"));
        String prompt = cleanPrompt(request.getPrompt());

        String suggested;
        if ("TITLE".equals(target)) {
            suggested = buildTitle(topic, prompt, request.getCurrentTitle());
        } else if ("DESCRIPTION".equals(target)) {
            suggested = buildDescription(topic, prompt, request.getCurrentTitle(), request.getCurrentDescription());
        } else {
            suggested = "Please follow this instruction carefully: " + prompt + ". Keep the explanation clear, structured, and easy for students to understand.";
        }

        return AiAssistResponse.builder()
                .reply("I generated a helpful " + target.toLowerCase(Locale.ROOT) + " draft for your " + topic.toLowerCase(Locale.ROOT) + ".")
                .suggestedText(suggested)
                .build();
    }

    private String buildTitle(String topic, String prompt, String currentTitle) {
        String source = !isBlank(currentTitle) ? currentTitle : prompt;
        String concise = source.replaceAll("[^a-zA-Z0-9 ]", " ").replaceAll("\\s+", " ").trim();
        if (concise.isBlank()) {
            concise = topic + " Learning Module";
        }
        String[] words = concise.split(" ");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < Math.min(words.length, 6); i++) {
            if (i > 0) builder.append(' ');
            builder.append(capitalizeWords(words[i]));
        }
        if (!builder.toString().toLowerCase(Locale.ROOT).contains(topic.toLowerCase(Locale.ROOT))) {
            return topic + " - " + builder;
        }
        return builder.toString();
    }

    private String buildDescription(String topic, String prompt, String title, String currentDescription) {
        String detail = !isBlank(currentDescription) ? currentDescription.trim() : prompt;
        return "Overview:\n"
                + "This " + topic.toLowerCase(Locale.ROOT) + " section titled \"" + title + "\" gives learners a clear and practical understanding of the topic.\n\n"
                + "Learning outcomes:\n"
                + "- Understand the core concepts in simple language.\n"
                + "- Follow the topic through classroom-friendly examples.\n"
                + "- Connect theory with real academic use cases.\n\n"
                + "Teaching flow:\n"
                + "1. Start with the basic definition.\n"
                + "2. Explain the workflow step by step.\n"
                + "3. Add one practical demo or example.\n"
                + "4. End with revision questions.";
    }

    private String cleanPrompt(String prompt) {
        return defaultValue(prompt, "help me write this").trim().replaceAll("\\s+", " ");
    }

    private String defaultValue(String value, String fallback) {
        return isBlank(value) ? fallback : value;
    }

    private String firstPresent(String... values) {
        for (String value : values) {
            if (!isBlank(value)) {
                return value;
            }
        }
        return "";
    }

    private String normalize(String value) {
        return defaultValue(value, "").trim().toUpperCase(Locale.ROOT);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isBlank();
    }

    private String capitalizeWords(String text) {
        String[] parts = defaultValue(text, "").toLowerCase(Locale.ROOT).split("\\s+");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }
        return builder.toString();
    }
}
