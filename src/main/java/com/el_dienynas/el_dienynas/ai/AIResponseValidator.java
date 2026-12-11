package com.el_dienynas.el_dienynas.ai;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AIResponseValidator {

    public static String validateAIAnswer(
            JsonNode result,
            JsonNode exams,
            JsonNode homework,
            boolean personalizationEnabled) {

        JsonNode answerNode = result.path("answer");

        if (!answerNode.isTextual() || answerNode.asText().isBlank()) {
            return "DI atsakymas yra tuščias.";
        }

        JsonNode questionTypeNode = result.path("questionType");

        if (!questionTypeNode.isTextual()) {
            return "Nenurodytas klausimo tipas.";
        }

        String questionType = questionTypeNode.asText();

        if (!questionType.equals("general")
                && !questionType.equals("diary")) {
            return "Neteisingas klausimo tipas.";
        }

        JsonNode consideredTasks = result.path("consideredTasks");

        if (!consideredTasks.isArray()) {
            return "DI negražino tinkamo užduočių sąrašo.";
        }

        if (questionType.equals("general")) {

            if (!consideredTasks.isEmpty()) {
                return "Bendro klausimo užduočių sąrašas turi būti tuščias.";
            }

            return "OK";
        }

        if (!personalizationEnabled) {

            if (!consideredTasks.isEmpty()) {
                return "Išjungus personalizaciją DI negali atsakyti į dienyno klausimus, susijusius su mokymosi darbotvarke.";
            }

            return "OK";
        }

        if (!exams.isArray() || !homework.isArray()) {
            return "Neteisingi mokinio dienyno duomenys.";
        }

        Map<String, JsonNode> expectedTasks = new HashMap<>();

        for (JsonNode exam : exams) {

            String id = exam.path("id").asText();

            if (id.isBlank()) {
                return "Egzaminui nenurodytas ID.";
            }

            String key = "exam:" + id;

            if (expectedTasks.put(key, exam) != null) {
                return "Pasikartoja egzamino ID: " + id;
            }
        }

        for (JsonNode task : homework) {

            String id = task.path("id").asText();

            if (id.isBlank()) {
                return "Namų darbui nenurodytas ID.";
            }

            String key = "homework:" + id;

            if (expectedTasks.put(key, task) != null) {
                return "Pasikartoja namų darbo ID: " + id;
            }
        }

        LocalDate today = LocalDate.now();

        for (Map.Entry<String, JsonNode> entry : expectedTasks.entrySet()) {

            JsonNode task = entry.getValue();

            String type = entry.getKey().startsWith("homework:")
                    ? "homework"
                    : "exam";

            String date = type.equals("exam")
                    ? task.path("date").asText()
                    : task.path("dueDate").asText();

            try {

                if (LocalDate.parse(date).isBefore(today)) {
                    return "Į DI perduotas jau praėjęs darbas: " + type;
                }

            } catch (DateTimeParseException e) {
                return "Neteisingas perduoto darbo datos formatas.";
            }
        }

        Set<String> foundTasks = new HashSet<>();

        for (JsonNode task : consideredTasks) {

            String type = task.path("type").asText();
            String id = task.path("id").asText();

            if (!type.equals("exam") && !type.equals("homework")) {
                return "Neteisingas darbo tipas.";
            }

            if (id.isBlank()) {
                return "Nenurodytas darbo ID.";
            }

            String key = type + ":" + id;

            if (!foundTasks.add(key)) {
                return "DI pakartotinai pateikė tą patį darbą: " + key;
            }

            if (!expectedTasks.containsKey(key)) {
                return "DI pateikė neegzistuojantį darbą: " + key;
            }

            JsonNode originalTask = expectedTasks.get(key);

            String expectedSubject =
                    originalTask.path("subject").asText();

            String actualSubject =
                    task.path("subject").asText();

            if (actualSubject.isBlank()
                    || !expectedSubject.equals(actualSubject)) {
                return "Neteisingas darbo dalykas: " + key;
            }

            String expectedDate = type.equals("exam")
                    ? originalTask.path("date").asText()
                    : originalTask.path("dueDate").asText();

            String actualDate = task.path("date").asText();

            if (!expectedDate.equals(actualDate)) {
                return "Neteisinga darbo data: " + key;
            }
        }

        String priorityResult = validateTaskPriorities(consideredTasks);

        if (!priorityResult.equals("OK")) {
            return priorityResult;
        }

        return "OK";
    }

    public static String validateTaskPriorities(JsonNode tasks) {
        LocalDate previousDate = null;
        int previousPriority = -1;

        for (JsonNode task : tasks) {
            String type = task.path("type").asText();
            String date = task.path("date").asText();

            LocalDate currentDate;

            try {
                currentDate = LocalDate.parse(date);
            } catch (DateTimeParseException e) {
                return "Neteisingas darbo datos formatas.";
            }

            int currentPriority;

            if (type.equals("exam")) {
                currentPriority = 1;
            } else if (type.equals("homework")) {
                currentPriority = 2;
            } else {
                return "Nežinomas darbo tipas.";
            }

            if (previousDate != null) {
                if (currentDate.isBefore(previousDate)) {
                    return "Nesilaikoma darbų datų tvarkos.";
                }

                if (currentDate.equals(previousDate)
                        && currentPriority < previousPriority) {
                    return "Nesilaikoma darbų prioritetų tvarkos.";
                }
            }

            previousDate = currentDate;
            previousPriority = currentPriority;
        }

        return "OK";
    }

}
