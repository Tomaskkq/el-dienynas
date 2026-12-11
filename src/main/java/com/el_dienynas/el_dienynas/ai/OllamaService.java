package com.el_dienynas.el_dienynas.ai;

import com.el_dienynas.el_dienynas.entity.Exam;
import com.el_dienynas.el_dienynas.entity.Homework;
import com.el_dienynas.el_dienynas.entity.OrganizationSettings;
import com.el_dienynas.el_dienynas.service.DiaryService;
import com.el_dienynas.el_dienynas.service.OrganizationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OllamaService {

    private final String ollamaUrl;

    private final String model;

    private final ObjectMapper mapper = new ObjectMapper();

    private final HttpClient client = HttpClient.newHttpClient();

    private final DiaryService diaryService;

    private final ConversationHistory conversationHistory;

    private final OrganizationService organizationService;

    public OllamaService(
            DiaryService diaryService,
            ConversationHistory conversationHistory,
            OrganizationService organizationService,
            @Value("${ollama.url}") String ollamaUrl,
            @Value("${ollama.model}") String model
    ) {
        this.diaryService = diaryService;
        this.conversationHistory = conversationHistory;
        this.organizationService = organizationService;
        this.ollamaUrl = ollamaUrl;
        this.model = model;
    }

    public String sendMessage(
            String message,
            Long studentId,
            Long organizationId
    ) throws Exception {

        OrganizationSettings settings =
                organizationService.getSettings(organizationId);

        boolean personalizationEnabled =
                settings.isAiPersonalizationEnabled();

        ArrayNode exams = mapper.createArrayNode();
        ArrayNode homework = mapper.createArrayNode();

        if (personalizationEnabled) {

            LocalDate today = LocalDate.now();

            List<Exam> examList =
                    diaryService.getStudentExams(studentId, organizationId)
                            .stream()
                            .filter(exam ->
                                    !exam.getDate().isBefore(today))
                            .collect(Collectors.toList());

            List<Homework> homeworkList =
                    diaryService.getStudentHomework(studentId, organizationId)
                            .stream()
                            .filter(item ->
                                    !item.getDueDate().isBefore(today))
                            .collect(Collectors.toList());

            for (Exam exam : examList) {

                ObjectNode node = mapper.createObjectNode();

                node.put("id", exam.getId());
                node.put("subject", exam.getSubject().getName());
                node.put("topic", exam.getTopic());
                node.put("date", exam.getDate().toString());

                exams.add(node);
            }

            for (Homework item : homeworkList) {

                ObjectNode node = mapper.createObjectNode();

                node.put("id", item.getId());
                node.put("subject", item.getSubject().getName());
                node.put("description", item.getDescription());
                node.put("dueDate", item.getDueDate().toString());

                homework.add(node);
            }
        }

        ObjectNode studentInfo = mapper.createObjectNode();

        studentInfo.put(
                "personalizationEnabled",
                personalizationEnabled
        );

        studentInfo.set("exams", exams);
        studentInfo.set("homework", homework);

        String studentData =
                mapper.writeValueAsString(studentInfo);

        ObjectNode requestBody = mapper.createObjectNode();

        requestBody.put("model", model);
        requestBody.put("stream", false);
        requestBody.put("format", "json");

        ArrayNode messages = requestBody.putArray("messages");

        ObjectNode systemMessage = mapper.createObjectNode();

        systemMessage.put("role", "system");
        systemMessage.put(
                "content",
                PromptBuilder.createSystemPrompt(studentData)
        );

        messages.add(systemMessage);

        for (JsonNode historyMessage :
                conversationHistory.getHistory(
                        studentId,
                        organizationId
                )) {

            messages.add(historyMessage.deepCopy());
        }

        ObjectNode userMessage = mapper.createObjectNode();

        userMessage.put("role", "user");
        userMessage.put("content", message);

        messages.add(userMessage);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        ollamaUrl.replaceAll("/+$", "") + "/api/chat"
                ))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(
                        mapper.writeValueAsString(requestBody)
                ))
                .build();

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        if (response.statusCode() != 200) {

            throw new RuntimeException(
                    "DI paslauga nepasiekiama. HTTP kodas: "
                            + response.statusCode()
            );
        }

        JsonNode jsonResponse =
                mapper.readTree(response.body());

        String content = jsonResponse
                .path("message")
                .path("content")
                .asText();

        if (content == null || content.isBlank()) {

            throw new RuntimeException(
                    "DI atsakymas negautas."
            );
        }

        JsonNode structuredAnswer;

        try {

            structuredAnswer = mapper.readTree(content);
            System.out.println("AI answer: " + content);

        } catch (Exception e) {

            throw new RuntimeException(
                    "DI pateikė netinkamo formato JSON atsakymą."
            );
        }

        String validationResult =
                AIResponseValidator.validateAIAnswer(
                        structuredAnswer,
                        exams,
                        homework,
                        personalizationEnabled
                );

        if (!validationResult.equals("OK")) {

            throw new RuntimeException(validationResult);
        }

        conversationHistory.saveExchange(
                studentId,
                organizationId,
                message,
                content
        );

        return structuredAnswer.path("answer").asText();
    }
}
