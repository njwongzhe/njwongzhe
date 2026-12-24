package my.utm.jpa.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Persistent Student Entity Mapped to the Students Table
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // Map Java camelCase property matricNo to SQL snake_case column matric_no.
    @Column(name = "matric_no")
    private String matricNo;

    // JPA requires a public or protected no-argument constructor.
    protected Student() {
    }

    public Student(String name, String matricNo) {
        this.name = name;
        this.matricNo = matricNo;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMatricNo() {
        return matricNo;
    }
}
