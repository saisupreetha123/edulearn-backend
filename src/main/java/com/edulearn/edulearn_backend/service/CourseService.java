package com.edulearn.edulearn_backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import com.edulearn.edulearn_backend.model.Course;
import com.edulearn.edulearn_backend.model.Lesson;
import com.edulearn.edulearn_backend.repository.CourseRepository;
import com.edulearn.edulearn_backend.repository.LessonRepository;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonRepository lessonRepository;

    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course createCourse(Course course) {
        // Save the course first to get the generated ID
        Course savedCourse = courseRepository.save(course);
        
        // If the course has lessons, update them with the correct courseId and save
        if (course.getLessons() != null && !course.getLessons().isEmpty()) {
            List<Lesson> lessons = course.getLessons();
            for (Lesson lesson : lessons) {
                lesson.setCourseId(savedCourse.getId());
            }
            lessonRepository.saveAll(lessons);
            savedCourse.setLessons(lessons);
        }
        
        return savedCourse;
    }

    public Course updateCourse(Long id, Course course) {
        if (courseRepository.existsById(id)) {
            course.setId(id);
            return courseRepository.save(course);
        }
        return null;
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }
}