package com.el_dienynas.el_dienynas.ai;

import com.el_dienynas.el_dienynas.entity.ConversationMessage;
import com.el_dienynas.el_dienynas.entity.Organization;
import com.el_dienynas.el_dienynas.entity.User;
import com.el_dienynas.el_dienynas.repository.ConversationMessageRepository;
import com.el_dienynas.el_dienynas.repository.OrganizationRepository;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class ConversationHistory {

    private final ConversationMessageRepository repository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final ObjectMapper mapper;

    public ConversationHistory(
            ConversationMessageRepository repository,
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            ObjectMapper mapper
    ) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public ArrayNode getHistory(
            Long studentId,
            Long organizationId
    ) {
        List<ConversationMessage> messages =
                repository
                        .findTop20ByOrganizationIdAndStudentIdOrderByIdDesc(
                                organizationId,
                                studentId
                        );

        Collections.reverse(messages);

        ArrayNode history = mapper.createArrayNode();

        for (ConversationMessage message : messages) {
            ObjectNode node = mapper.createObjectNode();
            node.put("role", message.getRole());
            node.put("content", message.getContent());
            history.add(node);
        }

        return history;
    }

    @Transactional
    public void saveExchange(
            Long studentId,
            Long organizationId,
            String userMessage,
            String assistantMessage
    ) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Student not found"));

        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Organization not found"));

        if (!student.getOrganization().getId().equals(organizationId)) {
            throw new AccessDeniedException("Organization mismatch");
        }

        repository.save(new ConversationMessage(
                organization, student, "user", userMessage
        ));

        repository.save(new ConversationMessage(
                organization, student, "assistant", assistantMessage
        ));
    }
}
