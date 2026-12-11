package com.el_dienynas.el_dienynas.service;

import com.el_dienynas.el_dienynas.entity.User;
import com.el_dienynas.el_dienynas.entity.Role;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final UserRepository userRepository;

    public StudentService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getStudent(Long studentId, Long organizationId) {

        User user = userRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Mokinys nerastas")
                );

        if (!user.getOrganization().getId().equals(organizationId)) {
            throw new RuntimeException("Prieiga uždrausta");
        }

        if (user.getRole() != Role.STUDENT) {
            throw new RuntimeException("Naudotojas nėra mokinys");
        }

        return user;
    }
}