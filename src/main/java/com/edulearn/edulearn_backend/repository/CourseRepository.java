package com.edulearn.edulearn_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.edulearn.edulearn_backend.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}