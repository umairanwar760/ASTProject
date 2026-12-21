package com.umair.app.student_courses.repository.mongo;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.StudentRepository;

public class MongoStudentRepository implements StudentRepository {

	private final MongoCollection<Document> studentCollection;
	private ClientSession session;

	public MongoStudentRepository(MongoClient mongoClient, String dbName, String collectionName,
			ClientSession session) {
		this.studentCollection = mongoClient.getDatabase(dbName).getCollection(collectionName);
		this.session = session;
	}

	@Override
	public Student findById(String studentId) {
		Document id = new Document("id", studentId);
		Document document = studentCollection.find(session, id).first();
		if (document == null) {
			return null;
		}
		return new Student(document.getString("id"), document.getString("name"));
	}

	@Override
	public void save(Student student) {
		Document studentDocument = new Document().append("id", student.getStudentId()).append("name", student.getStudentName());
		studentCollection.insertOne(session, studentDocument);
	}

	@Override
	public boolean existsById(String studentId) {
		Document id = new Document("id", studentId);
		return studentCollection.find(session, id).first() != null;
	}
}