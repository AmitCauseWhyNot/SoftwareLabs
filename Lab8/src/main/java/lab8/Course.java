package lab8;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    String name;
    int code;
    int credits;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lecturer_id")
    Lecturer lecturer;

    @ManyToMany(mappedBy = "courses")
    Set<Student> students = new HashSet<>();

    @OneToMany(mappedBy = "course")
    @OrderBy("startTime")
    List<Lesson> lessons = new ArrayList<>();

    protected Course() {}

    Course(String name, int code, int credits, Lecturer lecturer) {
        this.name = name;
        this.code = code;
        this.credits = credits;
        this.lecturer = lecturer;
        lecturer.courses.add(this);
    }
}
