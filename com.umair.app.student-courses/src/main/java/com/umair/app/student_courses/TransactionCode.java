package com.umair.app.student_courses;

import java.util.function.Function;

import com.umair.app.student_courses.repository.CourseRegistrationRepository;

@FunctionalInterface
public interface TransactionCode<T> extends Function<CourseRegistrationRepository, T> {
}
