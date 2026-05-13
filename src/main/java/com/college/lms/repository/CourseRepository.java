package com.college.lms.repository;

import com.college.lms.entity.Course;
import com.college.lms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByEducator(User educator);
    List<Course> findByEnrolledStudentsContaining(User student);
}
