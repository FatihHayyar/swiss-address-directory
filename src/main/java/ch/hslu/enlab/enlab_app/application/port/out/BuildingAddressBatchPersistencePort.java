package ch.hslu.enlab.enlab_app.application.port.out;

import java.util.List;

public interface BuildingAddressBatchPersistencePort {

    void deleteAll();

    void saveBatch(List<BuildingAddressBatchRow> batch);

    record BuildingAddressBatchRow(
            Integer egaid,
            String street,
            String houseNumber,
            String zipCode,
            String city,
            String canton,
            Integer bfsNr
    ) {
    }
}