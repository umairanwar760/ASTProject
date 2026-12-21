package com.umair.app.student_courses.repository.mongo;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.repository.CourseRepository;

public class MongoCourseRepository implements CourseRepository {

	private MongoCollection<Document> courseCollection;
	private ClientSession session;

	public MongoCourseRepository(MongoClient mongoClient, String dbName, String collectionName, ClientSession session) {
		courseCollection = mongoClient.getDatabase(dbName).getCollection(collectionName);
		this.session = session;
	}

	@Override
	public Course findById(String courseId) {
		Document id = new Document("id", courseId);
		Document document = courseCollection.find(session, id).first();
		if (document == null) {
			return null;
		}
		return new Course(document.getString("id"), document.getString("name"));
	}

	@Override
	public void save(Course course) {
		Document courseDocument = new Document().append("id", course.getCourseId()).append("name", course.getCourseName());
		courseCollection.insertOne(session, courseDocument);
	}

	@Override
	public boolean existsById(String courseId) {
		Document id = new Document("id", courseId);
		return courseCollection.find(session, id).first() != null;

	}
}
