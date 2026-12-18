package dev.bugflow.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class IssueComment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long issueId;
 @Column(nullable=false,length=2000) public String message;
 public String authorEmail;
 public LocalDateTime createdAt=LocalDateTime.now();
}
