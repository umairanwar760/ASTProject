package com.umair.app.student_courses.model;

public class Student {

	private String id;
	private String name;

	public Student(String StudentId, String StudentName) {
		if (StudentId == null || StudentId.isEmpty()) {
			throw new IllegalArgumentException("Student requires an Id");
		}
		if (StudentName == null || StudentName.isEmpty()) {
			throw new IllegalArgumentException("Student requires a name");
		}
		this.id = StudentId;
		this.name = StudentName;
	}

	public String getStudentId() {
		return id;
	}

	public String getStudentName() {
		return name;
	}

}
