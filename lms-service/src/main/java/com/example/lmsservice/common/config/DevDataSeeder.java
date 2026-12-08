package com.example.lmsservice.common.config;

import com.example.lmsservice.cohort.entity.Cohort;
import com.example.lmsservice.cohort.entity.CohortStatus;
import com.example.lmsservice.cohort.repository.CohortRepository;
import com.example.lmsservice.course.entity.Course;
import com.example.lmsservice.course.entity.CourseLevel;
import com.example.lmsservice.course.entity.CourseStatus;
import com.example.lmsservice.course.repository.CourseRepository;
import com.example.lmsservice.lesson.entity.Lesson;
import com.example.lmsservice.lesson.repository.LessonRepository;
import com.example.lmsservice.user.entity.Role;
import com.example.lmsservice.user.entity.User;
import com.example.lmsservice.user.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataSeeder {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final CohortRepository cohortRepository;

    @PostConstruct
    @Transactional
    public void seedData() {
        if (userRepository.count() > 0) {
            log.info("Database already seeded, skipping dev seed data.");
            return;
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String defaultPassword = encoder.encode("Password123!");

        // 1. 1 Admin
        User admin = new User();
        admin.setFullName("System Admin");
        admin.setEmail("admin@routelms.com");
        admin.setPassword(defaultPassword);
        admin.setPhone("01000000001");
        admin.setRole(Role.ADMIN);

        // 2. 2 Instructors
        User instructor1 = new User();
        instructor1.setFullName("Ahmed Hassan");
        instructor1.setEmail("ahmed.instructor@routelms.com");
        instructor1.setPassword(defaultPassword);
        instructor1.setPhone("01000000002");
        instructor1.setRole(Role.INSTRUCTOR);

        User instructor2 = new User();
        instructor2.setFullName("Sara Mahmoud");
        instructor2.setEmail("sara.instructor@routelms.com");
        instructor2.setPassword(defaultPassword);
        instructor2.setPhone("01000000003");
        instructor2.setRole(Role.INSTRUCTOR);

        userRepository.saveAll(List.of(admin, instructor1, instructor2));

        // 3. 5 Students
        for (int i = 1; i <= 5; i++) {
            User student = new User();
            student.setFullName("Student Number " + i);
            student.setEmail("student" + i + "@routelms.com");
            student.setPassword(defaultPassword);
            student.setPhone("0110000000" + i);
            student.setRole(Role.STUDENT);
            userRepository.save(student);
        }

        // 4. 3 Courses (each with 3 lessons)
        Course course1 = new Course();
        course1.setTitle("Java Fundamentals & OOP");
        course1.setDescription("Core Java syntax, collections, and object-oriented programming principles.");
        course1.setLevel(CourseLevel.BEGINNER);
        course1.setStatus(CourseStatus.PUBLISHED);
        course1.setInstructor(instructor1);
        course1 = courseRepository.save(course1);

        createLessonsForCourse(course1, List.of(
                "Variables, Types, and Control Flow",
                "Classes, Objects, and Encapsulation",
                "Inheritance, Polymorphism, and Interfaces"
        ));

        Course course2 = new Course();
        course2.setTitle("Spring Boot REST APIs");
        course2.setDescription("Building production-ready RESTful services with Spring Boot and JPA.");
        course2.setLevel(CourseLevel.INTERMEDIATE);
        course2.setStatus(CourseStatus.PUBLISHED);
        course2.setInstructor(instructor1);
        course2.setPrerequisite(course1);
        course2 = courseRepository.save(course2);

        createLessonsForCourse(course2, List.of(
                "Spring IoC Container & Dependency Injection",
                "Building REST Controllers & Validation",
                "Spring Data JPA & Transaction Management"
        ));

        Course course3 = new Course();
        course3.setTitle("Microservices & Docker Architecture");
        course3.setDescription("Designing resilient distributed systems with Docker, Redis, and inter-service communication.");
        course3.setLevel(CourseLevel.ADVANCED);
        course3.setStatus(CourseStatus.PUBLISHED);
        course3.setInstructor(instructor2);
        course3 = courseRepository.save(course3);

        createLessonsForCourse(course3, List.of(
                "Containerizing Spring Boot Applications",
                "Caching Strategies with Redis",
                "Inter-Service REST Clients & Security"
        ));

        // 5. 1 Open Cohort
        Cohort cohort = new Cohort();
        cohort.setCourse(course1);
        cohort.setName("Java Fundamentals — Cohort 1");
        cohort.setStartDate(LocalDate.now().plusDays(7));
        cohort.setEndDate(LocalDate.now().plusDays(67));
        cohort.setCapacity(30);
        cohort.setStatus(CohortStatus.OPEN);
        cohortRepository.save(cohort);

        log.info("Dev seed data loaded successfully!");
    }

    private void createLessonsForCourse(Course course, List<String> titles) {
        for (int i = 0; i < titles.size(); i++) {
            Lesson lesson = new Lesson();
            lesson.setCourse(course);
            lesson.setTitle(titles.get(i));
            lesson.setContent("Detailed lesson content for: " + titles.get(i) + ". Covers core concepts and practical examples.");
            lesson.setOrderIndex(i + 1);
            lesson.setDurationMinutes(45);
            lessonRepository.save(lesson);
        }
    }
}