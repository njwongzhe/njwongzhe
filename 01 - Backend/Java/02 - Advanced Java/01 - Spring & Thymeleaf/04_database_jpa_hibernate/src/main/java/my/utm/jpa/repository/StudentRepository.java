package my.utm.jpa.repository;

import my.utm.jpa.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data JPA Repository for Student Entities
// JpaRepository<T, ID> takes the entity class (Student) and primary key type (Long).
public interface StudentRepository extends JpaRepository<Student, Long> {
}
