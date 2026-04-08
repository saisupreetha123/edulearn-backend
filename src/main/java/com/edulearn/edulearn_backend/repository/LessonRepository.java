package com.edulearn.edulearn_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.edulearn.edulearn_backend.model.Lesson;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
}
