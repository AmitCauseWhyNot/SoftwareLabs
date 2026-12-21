package lab8;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lecturers")
public class Lecturer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    String firstName;
    String lastName;
    String specialty;
    String email;

    @OneToMany(mappedBy = "lecturer")
    List<Course> courses = new ArrayList<>();

    protected Lecturer() {}

    Lecturer(String firstName, String lastName, String specialty, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialty = specialty;
        this.email = email;
    }

    String fullName() {
        return firstName + " " + lastName;
    }
}
