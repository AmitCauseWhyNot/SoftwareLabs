package lab8;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lessons")
public class Lesson {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    LocalDateTime startTime;
    int durationHours;
    String room;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    Course course;

    protected Lesson() {}

    Lesson(Course course, LocalDateTime startTime, int durationHours, String room) {
        this.course = course;
        this.startTime = startTime;
        this.durationHours = durationHours;
        this.room = room;
        course.lessons.add(this);
    }
}
