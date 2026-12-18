package dev.bugflow.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class Issue {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,length=180) public String title;
 @Column(nullable=false,length=5000) public String description;
 @Column(nullable=false) public String status="OPEN";
 @Column(nullable=false) public String priority="MEDIUM";
 @Column(nullable=false) public String severity="MEDIUM";
 public String reporterEmail;
 public String assigneeEmail;
 public String sprintName;
 public LocalDateTime createdAt=LocalDateTime.now();
 public LocalDateTime updatedAt=LocalDateTime.now();
 public LocalDateTime resolvedAt;
 @PreUpdate public void update(){updatedAt=LocalDateTime.now();}
}
