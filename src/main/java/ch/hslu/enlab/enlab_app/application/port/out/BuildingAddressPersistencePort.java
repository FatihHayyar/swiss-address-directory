package ch.hslu.enlab.enlab_app.application.port.out;

import ch.hslu.enlab.enlab_app.domain.entity.BuildingAddress;

import java.util.List;

public interface BuildingAddressPersistencePort {

    List<BuildingAddress> findTop20ByStreetContainingIgnoreCase(String street);

}