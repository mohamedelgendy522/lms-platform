package com.example.lmsservice.course.controller;

import com.example.lmsservice.common.dto.PageResponse;
import com.example.lmsservice.course.dto.CourseRequest;
import com.example.lmsservice.course.dto.CourseResponse;
import com.example.lmsservice.course.entity.CourseLevel;
import com.example.lmsservice.course.service.CourseService;
import com.example.lmsservice.lesson.dto.LessonRequest;
import com.example.lmsservice.lesson.dto.LessonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;


    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<CourseResponse> createCourse(@RequestBody CourseRequest courseRequest, Authentication authentication){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.createCourse(courseRequest, authentication.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<CourseResponse> updateCourse(@PathVariable Long id
            ,@RequestBody CourseRequest courseRequest
            ,Authentication authentication){
        return ResponseEntity.status(HttpStatus.OK)
                .body(courseService.updateCourse(id,courseRequest,authentication.getName()));
    }

    @PostMapping("/{id}/lessons")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<LessonResponse> addLesson(@PathVariable Long id
            , @RequestBody LessonRequest lessonRequest
            , Authentication authentication){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.addLesson(id, lessonRequest, authentication.getName()));
    }


    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<CourseResponse> publishCourse(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(courseService.publishCourse(id, authentication.getName()));
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<CourseResponse> archiveCourse(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(courseService.archiveCourse(id, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<PageResponse<CourseResponse>> listCourses(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) CourseLevel level,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String sort
    ) {
        return ResponseEntity.ok(courseService.listCourses(q, level, tag, page, size, sort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseDetails(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseDetails(id));
    }
}

