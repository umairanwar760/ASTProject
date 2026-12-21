package com.umair.app.student_courses.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.umair.app.student_courses.model.Course;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.model.Student;
import com.umair.app.student_courses.repository.mongo.MongoRegistrationRepository;

public class RegistrationRepositoryIT {

	private static final String DATABASE_NAME = "student_courses";
	private static final String COLLECTION_NAME = "registrations";
	public static final String COURSE_ID = "c1";
	public static final String COURSE_NAME = "Mathematics";
	public static final String COURSE_ID_2 = "c2";
	public static final String COURSE_NAME_2 = "Physics";
	public static final String STUDENT_ID = "s1";
	public static final String STUDENT_NAME = "Alice";
	public static final String STUDENT_ID_2 = "s2";
	public static final String STUDENT_NAME_2 = "Bob";

	@ClassRule
	public static MongoDBContainer mongo = new MongoDBContainer("mongo:5");

	private MongoClient mongoClient;
	private MongoRegistrationRepository registrationRepository;
	private MongoCollection<Document> registrationCollection;
	private ClientSession session;

	@Before
	public void setUp() {
		mongoClient = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getFirstMappedPort()));
		session = mongoClient.startSession();
		registrationRepository = new MongoRegistrationRepository(mongoClient, DATABASE_NAME, COLLECTION_NAME, session);
		MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
		database.drop();
		registrationCollection = database.getCollection(COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		if (mongoClient != null) {
			mongoClient.close();
		}
		if (session != null) {
			session.close();
		}
	}
	
	@Test
	public void testSaveRegistrationIsRolledBack() {
		session.startTransaction();
		try {
			registrationRepository.save(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID, COURSE_NAME)));

			assertThat(retrieveAllRegistrations()).isNotEmpty();

			session.abortTransaction();
		} finally {
			if (session.hasActiveTransaction()) {
				session.abortTransaction();
			}
		}
		assertThat(registrationCollection.find(new Document("studentId", STUDENT_ID).append("courseId", COURSE_ID)).first()).isNull();
	}

	@Test
	public void testCommittedCourseIsPersisted() {
		
		session.startTransaction();
		try {
			registrationRepository.save(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID, COURSE_NAME)));
			session.commitTransaction();
		} finally {
			if (session.hasActiveTransaction()) {
				session.abortTransaction();
			}
		}
		Document saved = registrationCollection.find(new Document("studentId", STUDENT_ID).append("courseId", COURSE_ID)).first();

		assertThat(saved).isNotNull();

	}
	@Test
	public void testExistsReturnsFalseWhenNoneExist() {
		boolean exists = registrationRepository.exists(STUDENT_ID, COURSE_ID);

		assertThat(exists).isFalse();
	}

	@Test
	public void testExistsReturnsFalseWhenAnotherRegitrationExist() {
		InsertInDB(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID, COURSE_NAME)));

		assertThat(registrationRepository.exists(STUDENT_ID_2, COURSE_ID_2)).isFalse();
	}

	@Test
	public void testExistsReturnsTrueWhenRegistrationExists() {
		InsertInDB(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID, COURSE_NAME)));

		assertThat(registrationRepository.exists(STUDENT_ID, COURSE_ID)).isTrue();
	}

	@Test
	public void testExistsReturnsFalseWhenSameStudentButDifferentCourse() {
		InsertInDB(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID, COURSE_NAME)));

		assertThat(registrationRepository.exists(STUDENT_ID, COURSE_ID_2)).isFalse();
	}

	@Test
	public void testExistsReturnsFalseWhenSameCourseButDifferentStudent() {
		InsertInDB(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID, COURSE_NAME)));

		assertThat(registrationRepository.exists(STUDENT_ID_2, COURSE_ID)).isFalse();
	}

	@Test
	public void testSaveRegistrationInDatabase() {
		Student student = new Student(STUDENT_ID, STUDENT_NAME);
		Course course = new Course(COURSE_ID, COURSE_NAME);
		registrationRepository.save(new Registration(student, course));

		List<Registration> registrations = retrieveAllRegistrations();
		assertThat(retrieveAllRegistrations()).hasSize(1);
		assertThat(registrations.get(0).getStudent().getStudentId()).isEqualTo(STUDENT_ID);
		assertThat(registrations.get(0).getCourse().getCourseId()).isEqualTo(COURSE_ID);
	}

	@Test
	public void testReturnEmptyListWhenStudentHasNoRegistrations() {
		List<Registration> registrationsForStudent = registrationRepository.findByStudentId(STUDENT_ID);

		assertThat(registrationsForStudent).isEmpty();
	}

	@Test
	public void testReturnRegistrationForStudentWhenOneRegistrationExists() {
		InsertInDB(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID, COURSE_NAME)));

		List<Registration> registrationsForStudent = registrationRepository.findByStudentId(STUDENT_ID);

		assertThat(registrationsForStudent).hasSize(1);
		assertThat(registrationsForStudent.get(0).getStudent().getStudentId()).isEqualTo(STUDENT_ID);
		assertThat(registrationsForStudent.get(0).getCourse().getCourseId()).isEqualTo(COURSE_ID);
	}

	@Test
	public void testReturnRegistrationForStudentWhenMultipleRegistrationExists() {
		InsertInDB(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID, COURSE_NAME)));
		InsertInDB(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID_2, COURSE_NAME_2)));

		List<Registration> registrationsForStudent = registrationRepository.findByStudentId(STUDENT_ID);

		assertThat(registrationsForStudent).hasSize(2);
		assertThat(registrationsForStudent).extracting(r -> r.getStudent().getStudentId(), r -> r.getCourse().getCourseId())
				.containsExactlyInAnyOrder(tuple(STUDENT_ID, COURSE_ID), tuple(STUDENT_ID, COURSE_ID_2));
	}

	@Test
	public void testShouldNotReturnRegistrationsBelongingToOtherStudents() {
		InsertInDB(new Registration(new Student(STUDENT_ID, STUDENT_NAME), new Course(COURSE_ID, COURSE_NAME)));
		InsertInDB(new Registration(new Student(STUDENT_ID_2, STUDENT_NAME_2), new Course(COURSE_ID, COURSE_NAME)));

		List<Registration> registrationsForStudent = registrationRepository.findByStudentId(STUDENT_ID);

		assertThat(registrationsForStudent).hasSize(1);
		assertThat(registrationsForStudent.get(0).getStudent().getStudentId()).isEqualTo(STUDENT_ID);
	}

	private List<Registration> retrieveAllRegistrations() {
		return StreamSupport.stream(registrationCollection.find(session).spliterator(), false)
				.map(document -> new Registration(
						new Student("" + document.get("studentId"), "" + document.get("studentName")),
						new Course("" + document.get("courseId"), "" + document.get("courseName"))))
				.collect(Collectors.toList());
	}

	private void InsertInDB(Registration registration) {
		registrationCollection.insertOne(session, new Document().append("studentId", registration.getStudent().getStudentId())
				.append("studentName", registration.getStudent().getStudentName())
				.append("courseId", registration.getCourse().getCourseId())
				.append("courseName", registration.getCourse().getCourseName()));

	}
}
