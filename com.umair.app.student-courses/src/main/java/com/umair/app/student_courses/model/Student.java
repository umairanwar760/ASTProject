package com.umair.app.student_courses.model;

public class Student {

	private String id;
	private String name;

	public Student(String id, String name) {
		if (id == null || id.isEmpty()) {
			throw new IllegalArgumentException("Student requires an Id");
		}
		if (name == null || name.isEmpty()) {
			throw new IllegalArgumentException("Student requires a name");
		}
		this.id = id;
		this.name = name;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

}
