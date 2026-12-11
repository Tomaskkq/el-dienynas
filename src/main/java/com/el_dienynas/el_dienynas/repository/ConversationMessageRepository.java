package com.el_dienynas.el_dienynas.repository;

import com.el_dienynas.el_dienynas.entity.ConversationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationMessageRepository
        extends JpaRepository<ConversationMessage, Long> {

    List<ConversationMessage>
    findTop20ByOrganizationIdAndStudentIdOrderByIdDesc(
            Long organizationId,
            Long studentId
    );

    void deleteByOrganizationIdAndStudentId(
            Long organizationId,
            Long studentId
    );
}