package com.umair.app.student_courses.model;

public class Course {

    private final String id;
    private final String name;

    public Course(String courseId, String courseName) {
    	if (courseId == null || courseId.isEmpty()) {
            throw new IllegalArgumentException("Course requires an Id");
        }
        if (courseName == null || courseName.isEmpty()) {
            throw new IllegalArgumentException("Course requires a name");
        }
        this.id = courseId;
        this.name = courseName;
    }

    public String getCourseId() {
        return id;
    }

    public String getCourseName() {
        return name;
    }
}
