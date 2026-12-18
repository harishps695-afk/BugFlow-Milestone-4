package dev.bugflow.model;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity
@Table(name="sprints")
public class Sprint {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String name;
 public LocalDate startDate;
 public LocalDate endDate;
 @Column(nullable=false) public String status="PLANNED";
}
