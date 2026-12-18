package dev.bugflow.model;
import jakarta.persistence.*;import java.time.LocalDateTime;
@Entity
public class IssueAttachment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long issueId;
 @Column(nullable=false) public String originalName;
 @Column(nullable=false) public String storedName;
 public String contentType;
 public long size;
 public String uploadedBy;
 public LocalDateTime uploadedAt=LocalDateTime.now();
}
