package com.el_dienynas.el_dienynas.service;

import com.el_dienynas.el_dienynas.entity.*;
import com.el_dienynas.el_dienynas.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TeacherService {

    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final HomeworkRepository homeworkRepository;
    private final ExamRepository examRepository;

    public TeacherService(
            UserRepository userRepository,
            SubjectRepository subjectRepository,
            GradeRepository gradeRepository,
            HomeworkRepository homeworkRepository,
            ExamRepository examRepository
    ) {
        this.userRepository = userRepository;
        this.subjectRepository = subjectRepository;
        this.gradeRepository = gradeRepository;
        this.homeworkRepository = homeworkRepository;
        this.examRepository = examRepository;
    }

    public List<User> getStudents(Long teacherId, Long organizationId) {
        User teacher = getTeacher(teacherId, organizationId);

        return userRepository.findAllByOrganizationIdAndRoleAndClassName(
                organizationId,
                Role.STUDENT,
                teacher.getClassName()
        );
    }

    public List<Subject> getSubjects(Long organizationId) {
        return subjectRepository.findAllByOrganizationId(organizationId);
    }

    @Transactional
    public Grade addGrade(
            Long teacherId,
            Long studentId,
            Long subjectId,
            Long organizationId,
            int value,
            String description,
            LocalDate date
    ) {
        User teacher = getTeacher(teacherId, organizationId);
        User student = getStudent(teacher, studentId, organizationId);
        Subject subject = getSubject(subjectId, organizationId);

        if (value < 1 || value > 10) {
            throw new RuntimeException("Pažymys turi būti nuo 1 iki 10");
        }

        if (date == null || date.isAfter(LocalDate.now())) {
            throw new RuntimeException("Netinkama pažymio data");
        }

        Grade grade = new Grade(
                student,
                subject,
                value,
                description,
                date,
                student.getOrganization()
        );

        return gradeRepository.save(grade);
    }

    @Transactional
    public List<Homework> addHomeworkToClass(
            Long teacherId,
            Long subjectId,
            Long organizationId,
            String description,
            LocalDate dueDate
    ) {
        User teacher = getTeacher(teacherId, organizationId);
        Subject subject = getSubject(subjectId, organizationId);

        if (description == null || description.isBlank()) {
            throw new RuntimeException("Namų darbų aprašymas privalomas");
        }

        if (dueDate == null || dueDate.isBefore(LocalDate.now())) {
            throw new RuntimeException("Netinkama namų darbų atlikimo data");
        }

        List<User> students = userRepository.findAllByOrganizationIdAndRoleAndClassName(
                organizationId,
                Role.STUDENT,
                teacher.getClassName()
        );

        List<Homework> homework = students.stream()
                .map(student -> new Homework(
                        student,
                        subject,
                        description,
                        dueDate,
                        student.getOrganization()
                ))
                .toList();

        return homeworkRepository.saveAll(homework);
    }

    @Transactional
    public List<Exam> addExamToClass(
            Long teacherId,
            Long subjectId,
            Long organizationId,
            String topic,
            LocalDate date
    ) {
        User teacher = getTeacher(teacherId, organizationId);
        Subject subject = getSubject(subjectId, organizationId);

        if (topic == null || topic.isBlank()) {
            throw new RuntimeException("Kontrolinio darbo tema privaloma");
        }

        if (date == null || date.isBefore(LocalDate.now())) {
            throw new RuntimeException("Netinkama kontrolinio darbo data");
        }

        List<User> students = userRepository.findAllByOrganizationIdAndRoleAndClassName(
                organizationId,
                Role.STUDENT,
                teacher.getClassName()
        );

        List<Exam> exams = students.stream()
                .map(student -> new Exam(
                        student,
                        subject,
                        topic,
                        date,
                        student.getOrganization()
                ))
                .toList();

        return examRepository.saveAll(exams);
    }

    public List<Grade> getStudentGrades(
            Long teacherId,
            Long studentId,
            Long organizationId
    ) {
        User teacher = getTeacher(teacherId, organizationId);
        getStudent(teacher, studentId, organizationId);

        return gradeRepository.findAllByStudentIdAndOrganizationId(
                studentId,
                organizationId
        );
    }

    public List<Homework> getStudentHomework(
            Long teacherId,
            Long studentId,
            Long organizationId
    ) {
        User teacher = getTeacher(teacherId, organizationId);
        getStudent(teacher, studentId, organizationId);

        return homeworkRepository.findAllByStudentIdAndOrganizationId(
                studentId,
                organizationId
        );
    }

    public List<Exam> getStudentExams(
            Long teacherId,
            Long studentId,
            Long organizationId
    ) {
        User teacher = getTeacher(teacherId, organizationId);
        getStudent(teacher, studentId, organizationId);

        return examRepository.findAllByStudentIdAndOrganizationId(
                studentId,
                organizationId
        );
    }

    private User getTeacher(Long teacherId, Long organizationId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Mokytojas nerastas"));

        if (!teacher.getOrganization().getId().equals(organizationId)
                || teacher.getRole() != Role.TEACHER
                || teacher.getClassName() == null
                || teacher.getClassName().isBlank()) {
            throw new AccessDeniedException("Netinkamas mokytojas arba nepriskirta klasė");
        }

        return teacher;
    }

    private User getStudent(
            User teacher,
            Long studentId,
            Long organizationId
    ) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Mokinys nerastas"));

        if (!student.getOrganization().getId().equals(organizationId)
                || student.getRole() != Role.STUDENT
                || !teacher.getClassName().equals(student.getClassName())) {
            throw new AccessDeniedException("Mokinys nepriklauso jūsų klasei");
        }

        return student;
    }

    private Subject getSubject(Long subjectId, Long organizationId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Dalykas nerastas"));

        if (!subject.getOrganization().getId().equals(organizationId)) {
            throw new AccessDeniedException("Netinkamas dalykas");
        }

        return subject;
    }
}