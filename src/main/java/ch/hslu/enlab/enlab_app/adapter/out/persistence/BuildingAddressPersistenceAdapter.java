package ch.hslu.enlab.enlab_app.adapter.out.persistence;

import ch.hslu.enlab.enlab_app.domain.entity.BuildingAddress;
import ch.hslu.enlab.enlab_app.domain.repository.BuildingAddressRepository;
import ch.hslu.enlab.enlab_app.application.port.out.BuildingAddressPersistencePort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BuildingAddressPersistenceAdapter implements BuildingAddressPersistencePort {

    private final BuildingAddressRepository buildingAddressRepository;

    public BuildingAddressPersistenceAdapter(BuildingAddressRepository buildingAddressRepository) {
        this.buildingAddressRepository = buildingAddressRepository;
    }

    @Override
    public List<BuildingAddress> findTop20ByStreetContainingIgnoreCase(String street) {
        return buildingAddressRepository.findTop20ByStreetContainingIgnoreCase(street);
    }
}