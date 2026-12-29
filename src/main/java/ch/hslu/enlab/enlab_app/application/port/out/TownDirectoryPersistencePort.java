package ch.hslu.enlab.enlab_app.application.port.out;

import ch.hslu.enlab.enlab_app.domain.entity.Gemeinde;
import ch.hslu.enlab.enlab_app.domain.entity.Ortschaft;

import java.util.Collection;
import java.util.List;

public interface TownDirectoryPersistencePort {

    void deleteAllTownDirectoryData();

    void saveGemeinden(Collection<Gemeinde> gemeinden);

    void saveOrtschaften(List<Ortschaft> ortschaften);
}