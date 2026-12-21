package lab8;

import javax.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "students")
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    int studentNumber;
    String firstName;
    String lastName;
    String email;

    @ManyToMany
    @JoinTable(name = "enrollments",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id"))
    @OrderBy("code")
    Set<Course> courses = new LinkedHashSet<>();

    protected Student() {}

    Student(int studentNumber, String firstName, String lastName, String email, Course... courses) {
        this.studentNumber = studentNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        for (Course course : courses) {
            this.courses.add(course);
            course.students.add(this);
        }
    }
}
