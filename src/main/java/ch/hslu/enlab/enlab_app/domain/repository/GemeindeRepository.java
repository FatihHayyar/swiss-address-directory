package ch.hslu.enlab.enlab_app.domain.repository;

import ch.hslu.enlab.enlab_app.domain.entity.Gemeinde;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GemeindeRepository extends JpaRepository<Gemeinde, Integer> {
}