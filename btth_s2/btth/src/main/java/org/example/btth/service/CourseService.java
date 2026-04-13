package org.example.btth.service;

import org.example.btth.model.Course;
import org.example.btth.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class CourseService {
    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    public List<Course> filterCourses(String level, BigDecimal maxFee) {
        String normalizedLevel = level == null ? "ALL" : level.trim().toUpperCase(Locale.ROOT);
        BigDecimal feeLimit = maxFee == null ? new BigDecimal("999999999") : maxFee;

        return repository.findAll().stream()
                .filter(course -> "ALL".equals(normalizedLevel)
                        || course.getLevel().equalsIgnoreCase(level))
                .filter(course -> course.getFee().compareTo(feeLimit) <= 0)
                .toList();
    }

    public Optional<Course> getByCode(String code) {
        return repository.findByCode(code);
    }

    public Optional<Course> getById(Long id) {
        return repository.findById(id);
    }

    public void updateCourse(Course course) {
        repository.save(course);
    }

    public boolean canDelete(Long id) {
        return repository.findById(id)
                .map(course -> course.getStudentCount() == 0)
                .orElse(false);
    }

    public boolean deleteCourse(Long id) {
        if (!canDelete(id)) {
            return false;
        }
        return repository.deleteById(id);
    }
}
