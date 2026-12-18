package dev.bugflow.repo;
import dev.bugflow.model.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IssueRepository extends JpaRepository<Issue,Long>{
 List<Issue> findAllByOrderByCreatedAtDesc();
 long countByStatus(String status);
}
