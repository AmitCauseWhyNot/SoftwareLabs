package lab8;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.time.LocalDateTime;
import java.util.Formatter;
import java.util.stream.Collectors;

public class App {
    public static void main(String[] args) {
        String password = System.getenv("LAB8_DB_PASSWORD");
        if (password == null && System.console() != null) {
            char[] input = System.console().readPassword("MySQL password: ");
            if (input != null) password = new String(input);
        }
        if (password == null) {
            System.err.println("Run in a terminal or set LAB8_DB_PASSWORD.");
            System.exit(1);
        }

        try (SessionFactory db = configuration()
                .setProperty("hibernate.connection.username", System.getenv().getOrDefault("LAB8_DB_USER", "root"))
                .setProperty("hibernate.connection.password", password)
                .buildSessionFactory()) {
            System.out.print(run(db));
        } catch (RuntimeException error) {
            Throwable cause = error;
            while (cause.getCause() != null) cause = cause.getCause();
            System.err.println("Lab8 could not access myFirstDataBase: " + cause.getMessage());
            System.exit(1);
        }
    }

    static Configuration configuration() {
        return new Configuration().addAnnotatedClass(Student.class).addAnnotatedClass(Lecturer.class)
                .addAnnotatedClass(Course.class).addAnnotatedClass(Lesson.class);
    }

    static String run(SessionFactory db) {
        try (Session session = db.openSession()) {
            var transaction = session.beginTransaction();
            try {
                // A lesson needs a course and a course needs a lecturer, so two checks suffice.
                if (session.createQuery("from Lecturer", Lecturer.class).setMaxResults(1).list().isEmpty()
                        && session.createQuery("from Student", Student.class).setMaxResults(1).list().isEmpty()) {
                    seed(session);
                    // Write pending enrollments, then load the reports from the database.
                    session.flush();
                    session.clear();
                }
                String output = report(session);
                transaction.commit();
                return output;
            } catch (RuntimeException error) {
                if (transaction.isActive()) transaction.rollback();
                throw error;
            }
        }
    }

    private static void seed(Session session) {
        Lecturer maya = new Lecturer("Maya", "Cohen", "Data systems", "maya@example.org");
        Lecturer dan = new Lecturer("Dan", "Bar", "Algorithms", "dan@example.org");
        Lecturer tal = new Lecturer("Tal", "Mor", "Networks", "tal@example.org");
        session.persist(maya);
        session.persist(dan);
        session.persist(tal);

        Course databases = new Course("Databases", 301, 4, maya);
        Course algorithms = new Course("Algorithms", 302, 4, dan);
        Course networks = new Course("Networks", 303, 3, tal);
        Course analytics = new Course("Data Analytics", 304, 3, maya);
        Course[] courses = {databases, algorithms, networks, analytics};
        for (Course course : courses) session.persist(course);

        session.persist(new Student(1001, "Noa", "Levi", "noa@example.org", databases, algorithms));
        session.persist(new Student(1002, "Ari", "Katz", "ari@example.org", databases, networks));
        session.persist(new Student(1003, "Lia", "Chen", "lia@example.org", analytics, algorithms));
        session.persist(new Student(1004, "Ron", "Paz", "ron@example.org", networks, analytics));
        session.persist(new Student(1005, "Eli", "Gil", "eli@example.org", algorithms, networks));
        session.persist(new Student(1006, "Yael", "Ram", "yael@example.org", analytics, databases));
        session.persist(new Student(1007, "Gal", "Sela", "gal@example.org", algorithms, databases));
        session.persist(new Student(1008, "Dana", "Noy", "dana@example.org", networks, analytics));

        LocalDateTime first = LocalDateTime.of(2026, 12, 6, 9, 0);
        for (int day = 0; day < courses.length; day++) {
            for (int week = 0; week < 3; week++) {
                session.persist(new Lesson(courses[day], first.plusDays(day).plusWeeks(week), 2, "A" + (101 + day)));
            }
        }
    }

    private static String report(Session session) {
        Formatter out = new Formatter();
        // Fetch lessons and enrollments separately to avoid multiplying rows for each course.
        var courses = session.createQuery("""
                select distinct c from Course c join fetch c.lecturer
                left join fetch c.lessons order by c.code""", Course.class).list();
        out.format("COURSES%nID | Name | Code | Credits | Lecturer ID | Lecturer%n");
        for (Course c : courses) {
            out.format("%d | %s | %d | %d | %d | %s%n", c.id, c.name, c.code, c.credits,
                    c.lecturer.id, c.lecturer.fullName());
        }

        out.format("%nSTUDENTS%nID | Number | Name | Email | Courses%n");
        for (Student s : session.createQuery("""
                select distinct s from Student s left join fetch s.courses
                order by s.studentNumber""", Student.class).list()) {
            String names = s.courses.stream().map(c -> c.name).collect(Collectors.joining(", "));
            out.format("%d | %d | %s %s | %s | %s%n", s.id, s.studentNumber, s.firstName, s.lastName, s.email, names);
        }

        out.format("%nLESSONS BY COURSE%nID | Start | Duration | Room%n");
        for (Course c : courses) {
            out.format("%d - %s%n", c.code, c.name);
            for (Lesson lesson : c.lessons) {
                out.format("  %d | %s | %d h | %s%n", lesson.id, lesson.startTime, lesson.durationHours, lesson.room);
            }
        }

        out.format("%nLECTURERS%nID | Name | Specialty | Email | Course count%n");
        for (Lecturer l : session.createQuery("""
                select distinct l from Lecturer l left join fetch l.courses order by l.id""", Lecturer.class).list()) {
            out.format("%d | %s | %s | %s | %d%n", l.id, l.fullName(), l.specialty, l.email, l.courses.size());
        }
        return out.toString();
    }
}
