package ch.hslu.enlab.enlab_app.adapter.out.persistence;

import ch.hslu.enlab.enlab_app.domain.entity.Gemeinde;
import ch.hslu.enlab.enlab_app.domain.entity.Ortschaft;
import ch.hslu.enlab.enlab_app.domain.repository.GemeindeRepository;
import ch.hslu.enlab.enlab_app.domain.repository.OrtschaftRepository;
import ch.hslu.enlab.enlab_app.application.port.out.TownDirectoryPersistencePort;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class TownDirectoryPersistenceAdapter implements TownDirectoryPersistencePort {

    private final GemeindeRepository gemeindeRepository;
    private final OrtschaftRepository ortschaftRepository;

    public TownDirectoryPersistenceAdapter(
            GemeindeRepository gemeindeRepository,
            OrtschaftRepository ortschaftRepository
    ) {
        this.gemeindeRepository = gemeindeRepository;
        this.ortschaftRepository = ortschaftRepository;
    }

    @Override
    public void deleteAllTownDirectoryData() {
        ortschaftRepository.deleteAllInBatch();
        gemeindeRepository.deleteAllInBatch();

        ortschaftRepository.flush();
        gemeindeRepository.flush();
    }

    @Override
    public void saveGemeinden(Collection<Gemeinde> gemeinden) {
        gemeindeRepository.saveAll(gemeinden);
        gemeindeRepository.flush();
    }

    @Override
    public void saveOrtschaften(List<Ortschaft> ortschaften) {
        ortschaftRepository.saveAll(ortschaften);
        ortschaftRepository.flush();
    }
}