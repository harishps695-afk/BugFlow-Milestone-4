package dev.bugflow.repo;
import dev.bugflow.model.IssueComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CommentRepository extends JpaRepository<IssueComment,Long>{ List<IssueComment> findByIssueIdOrderByCreatedAtAsc(Long issueId); }
