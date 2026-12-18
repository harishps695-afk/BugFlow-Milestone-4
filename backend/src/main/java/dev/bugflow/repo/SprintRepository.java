package dev.bugflow.repo;
import dev.bugflow.model.Sprint;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SprintRepository extends JpaRepository<Sprint,Long>{}
