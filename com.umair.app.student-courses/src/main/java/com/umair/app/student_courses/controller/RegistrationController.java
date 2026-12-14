package com.umair.app.student_courses.controller;

import java.util.List;

import com.umair.app.student_courses.TransactionManager;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;


public class RegistrationController {

    private final TransactionManager transactionManager;

    public RegistrationController(
            TransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public Registration register(String studentId, String courseId) {

        return transactionManager.doInTransaction(registrationRepository -> {
            Student student = registrationRepository.findStudentById(studentId);
            Course course = registrationRepository.findCourseById(courseId);
        	
            if(student == null) {
                throw new IllegalStateException("Student does not exist");
            }
            if(course == null) {
                throw new IllegalStateException("Course does not exist");
            }
            if (registrationRepository.exists(studentId, courseId)) {
                throw new IllegalStateException("Student is already registered to this course");
            }

            Registration registration = new Registration(student, course);
            registrationRepository.save(registration);
            return registration;
        });
    }
    
    public List<Registration> findRegistrationsForStudent(String studentId) {
		return transactionManager.doInTransaction(registrationRepository ->
        registrationRepository.findByStudentId(studentId));
	}

}
