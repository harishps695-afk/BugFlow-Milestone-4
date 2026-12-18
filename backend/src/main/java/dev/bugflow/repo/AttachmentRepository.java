package dev.bugflow.repo;
import dev.bugflow.model.IssueAttachment;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;
public interface AttachmentRepository extends JpaRepository<IssueAttachment,Long>{List<IssueAttachment> findByIssueIdOrderByUploadedAtDesc(Long issueId);}
