package com.example.lmsservice.course.repository;

import com.example.lmsservice.course.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {
}
