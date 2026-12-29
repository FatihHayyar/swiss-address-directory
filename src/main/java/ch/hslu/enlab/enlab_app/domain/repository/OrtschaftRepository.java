package ch.hslu.enlab.enlab_app.domain.repository;

import ch.hslu.enlab.enlab_app.domain.entity.Ortschaft;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrtschaftRepository extends JpaRepository<Ortschaft, Long> {
    Optional<Ortschaft> findByZipId(Integer zipId);
    List<Ortschaft> findByBfsNr(Integer bfsNr);
}