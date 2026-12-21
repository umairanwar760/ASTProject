package com.umair.app.student_courses.repository.mongo;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.RegistrationRepository;

public class MongoRegistrationRepository implements RegistrationRepository {
	private MongoCollection<Document> registrationCollection;
	private ClientSession session;

	public MongoRegistrationRepository(MongoClient mongoClient, String dbName, String collectionName,
			ClientSession session) {
		registrationCollection = mongoClient.getDatabase(dbName).getCollection(collectionName);
		this.session = session;
	}

	@Override
	public boolean exists(String studentId, String courseId) {
		Document registration = new Document("studentId", studentId).append("courseId", courseId);
		return registrationCollection.find(session, registration).first() != null;
	}

	@Override
	public void save(Registration registration) {
		Document registrationDocument = new Document().append("studentId", registration.getStudent().getStudentId())
				.append("studentName", registration.getStudent().getStudentName())
				.append("courseId", registration.getCourse().getCourseId())
				.append("courseName", registration.getCourse().getCourseName());
		
		registrationCollection.insertOne(session, registrationDocument);
	}

	@Override
	public List<Registration> findByStudentId(String studentId) {
		Document filter = new Document("studentId", studentId);
		List<Registration> registrations = StreamSupport
				.stream(registrationCollection.find(session, filter).spliterator(), false)
				.map(document -> new Registration(
						new Student("" + document.get("studentId"), "" + document.get("studentName")),
						new Course("" + document.get("courseId"), "" + document.get("courseName"))))
				.collect(Collectors.toList());
		return registrations;
	}

}
