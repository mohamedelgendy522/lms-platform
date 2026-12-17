package com.example.lmsservice.course.service;

import com.example.lmsservice.common.dto.PageResponse;
import com.example.lmsservice.course.dto.CourseRequest;
import com.example.lmsservice.course.dto.CourseResponse;
import com.example.lmsservice.course.entity.Course;
import com.example.lmsservice.course.entity.CourseLevel;
import com.example.lmsservice.course.entity.CourseStatus;
import com.example.lmsservice.course.entity.Tag;
import com.example.lmsservice.course.repository.CourseRepository;
import com.example.lmsservice.course.repository.TagRepository;
import com.example.lmsservice.lesson.dto.LessonRequest;
import com.example.lmsservice.lesson.dto.LessonResponse;
import com.example.lmsservice.lesson.entity.Lesson;
import com.example.lmsservice.lesson.repository.LessonRepository;
import com.example.lmsservice.user.entity.Role;
import com.example.lmsservice.user.entity.User;
import com.example.lmsservice.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;

    @Transactional
    public CourseResponse createCourse(CourseRequest courseRequest, String username) {
        String title = courseRequest.title().trim();

        if (courseRepository.existsByTitleIgnoreCase(title)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Course title already exists");
        }

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Course course = new Course();
        course.setInstructor(user);
        course.setTitle(title);
        course.setDescription(courseRequest.description().trim());
        course.setLevel(courseRequest.level());
        course.setStatus(CourseStatus.DRAFT);

        if (courseRequest.prerequisiteId() != null) {
            Course prerequisite = courseRepository.findById(courseRequest.prerequisiteId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prerequisite course not found"));
            course.setPrerequisite(prerequisite);
        }

        course.setTags(resolveTags(courseRequest.tags()));

        Course savedCourse = courseRepository.save(course);
        return CourseResponse.from(savedCourse);
    }

    @CacheEvict(value = "courses", key = "#id")
    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest courseRequest, String username) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        checkOwnershipOrAdmin(course, user);

        if (course.getStatus() == CourseStatus.ARCHIVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Archived course cannot be updated");
        }

        String title = courseRequest.title().trim();
        if (courseRepository.existsByTitleIgnoreCaseAndIdNot(title, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Course title already exists");
        }

        course.setTitle(title);
        course.setDescription(courseRequest.description().trim());
        course.setLevel(courseRequest.level());

        if (courseRequest.prerequisiteId() != null) {
            if (courseRequest.prerequisiteId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A course cannot be its own prerequisite");
            }
            Course prerequisite = courseRepository.findById(courseRequest.prerequisiteId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prerequisite course not found"));
            course.setPrerequisite(prerequisite);
        } else {
            course.setPrerequisite(null);
        }

        course.setTags(resolveTags(courseRequest.tags()));

        Course savedCourse = courseRepository.save(course);
        return CourseResponse.from(savedCourse);
    }

    @CacheEvict(value = "courses", key = "#courseId")
    @Transactional
    public LessonResponse addLesson(Long courseId, LessonRequest request, String username) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        checkOwnershipOrAdmin(course, user);

        if (lessonRepository.existsByCourseIdAndOrderIndex(courseId, request.orderIndex())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order index already exists in this course");
        }

        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        lesson.setTitle(request.title().trim());
        lesson.setContent(request.content().trim());
        lesson.setOrderIndex(request.orderIndex());
        lesson.setDurationMinutes(request.durationMinutes());

        Lesson savedLesson = lessonRepository.save(lesson);
        return LessonResponse.from(savedLesson);
    }

    @CacheEvict(value = "courses", key = "#id")
    @Transactional
    public CourseResponse publishCourse(Long id, String username) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        checkOwnershipOrAdmin(course, user);

        if (course.getStatus() != CourseStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only DRAFT courses can be published");
        }

        if (!lessonRepository.existsByCourseId(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course must have at least one lesson before publishing");
        }

        course.setStatus(CourseStatus.PUBLISHED);
        return CourseResponse.from(courseRepository.save(course));
    }

    @CacheEvict(value = "courses", key = "#id")
    @Transactional
    public CourseResponse archiveCourse(Long id, String username) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        checkOwnershipOrAdmin(course, user);

        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only PUBLISHED courses can be archived");
        }

        course.setStatus(CourseStatus.ARCHIVED);
        return CourseResponse.from(courseRepository.save(course));
    }

    @Cacheable(value = "courses", key = "#id")
    @Transactional(readOnly = true)
    public CourseResponse getCourseDetails(Long id) {
        Course course = courseRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        return CourseResponse.withLessons(course);
    }

    @Transactional(readOnly = true)
    public PageResponse<CourseResponse> listCourses(
            String q,
            CourseLevel level,
            String tag,
            int page,
            int size,
            String sort
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        Sort sortOrder = "title".equalsIgnoreCase(sort)
                ? Sort.by("title").ascending()
                : Sort.by("createdAt").descending();

        Pageable pageable = PageRequest.of(safePage, safeSize, sortOrder);

        String titlePattern = (q == null || q.isBlank()) ? null : "%" + q.trim().toLowerCase() + "%";
        String normalizedTag = (tag == null || tag.isBlank()) ? null : tag.trim().toLowerCase();

        Page<CourseResponse> result = courseRepository
                .findPublishedCourses(titlePattern, level, normalizedTag, pageable)
                .map(CourseResponse::from);

        return PageResponse.from(result);
    }

    private void checkOwnershipOrAdmin(Course course, User user) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isOwner = course.getInstructor().getId().equals(user.getId());
        if (!isAdmin && !isOwner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to modify this course");
        }
    }

    private Set<Tag> resolveTags(Set<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        if (tagNames == null || tagNames.isEmpty()) {
            return tags;
        }

        for (String rawName : tagNames) {
            String name = rawName.trim().toLowerCase();
            Tag tag = tagRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> {
                        Tag newTag = new Tag();
                        newTag.setName(name);
                        return tagRepository.save(newTag);
                    });
            tags.add(tag);
        }
        return tags;
    }
}