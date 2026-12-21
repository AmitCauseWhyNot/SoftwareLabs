package lab8;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;

import javax.persistence.PersistenceException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AppTest {
    private SessionFactory database() {
        return App.configuration()
                .setProperty("hibernate.connection.driver_class", "org.h2.Driver")
                .setProperty("hibernate.connection.url", "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL")
                .setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop")
                .buildSessionFactory();
    }

    @Test
    void persistsSampleOnceAndReportsAllRelationships() {
        try (SessionFactory db = database()) {
            String report = App.run(db);
            assertEquals(report, App.run(db));
            try (Session session = db.openSession()) {
                assertEquals(3L, session.createQuery("select count(*) from Lecturer", Long.class).getSingleResult());
                var students = session.createQuery("from Student", Student.class).list();
                var courses = session.createQuery("from Course", Course.class).list();
                assertEquals(8, students.size());
                assertEquals(4, courses.size());
                assertEquals(12L, session.createQuery("select count(*) from Lesson", Long.class).getSingleResult());
                for (Student student : students) {
                    assertTrue(student.id > 0);
                    assertTrue(student.courses.size() >= 2);
                    String line = report.lines().filter(s -> s.contains(student.email)).findFirst().orElseThrow();
                    for (Course course : student.courses) {
                        assertTrue(line.contains(course.name));
                        assertTrue(course.students.contains(student));
                    }
                }
                for (Course course : courses) {
                    assertFalse(course.students.isEmpty());
                    assertNotNull(course.lecturer);
                    assertTrue(course.lessons.size() >= 2);
                    for (Lesson lesson : course.lessons) {
                        assertSame(course, lesson.course);
                        assertTrue(report.contains(lesson.startTime + " | " + lesson.durationHours + " h | " + lesson.room));
                    }
                }
            }
            assertTrue(report.contains("1 | Databases | 301 | 4 | 1 | Maya Cohen"));
            assertTrue(report.contains("1 | 1001 | Noa Levi | noa@example.org | Databases, Algorithms"));
            assertTrue(report.contains("1 | Maya Cohen | Data systems | maya@example.org | 2"));
            assertTrue(report.contains("2026-12-06T09:00 | 2 h | A101"));
        }
    }

    @Test
    void failedInsertRollsBackEarlierRows() {
        try (SessionFactory db = database(); Session session = db.openSession()) {
            session.beginTransaction();
            session.createNativeQuery("alter table lessons add constraint no_lessons check (durationHours < 0)")
                    .executeUpdate();
            session.getTransaction().commit();
            assertThrows(PersistenceException.class, () -> App.run(db));
            assertEquals(0L, session.createQuery("select count(*) from Lecturer", Long.class).getSingleResult());
            assertEquals(0L, session.createQuery("select count(*) from Course", Long.class).getSingleResult());
        }
    }
}
