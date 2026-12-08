package engine.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import engine.model.Completion;

public interface CompletionRepository extends JpaRepository<Completion, Long> {

    Page<Completion> findByUserEmail(String userEmail, Pageable pageable);
}
