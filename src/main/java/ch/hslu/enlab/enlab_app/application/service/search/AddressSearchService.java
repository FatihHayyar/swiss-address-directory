package ch.hslu.enlab.enlab_app.application.service.search;

import ch.hslu.enlab.enlab_app.application.port.in.AddressSearchUseCase;
import ch.hslu.enlab.enlab_app.application.port.out.BuildingAddressPersistencePort;
import ch.hslu.enlab.enlab_app.dto.response.AddressSearchResponse;
import ch.hslu.enlab.enlab_app.domain.entity.BuildingAddress;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressSearchService implements AddressSearchUseCase {

    private final BuildingAddressPersistencePort buildingAddressPersistencePort;

    public AddressSearchService(BuildingAddressPersistencePort buildingAddressPersistencePort) {
        this.buildingAddressPersistencePort = buildingAddressPersistencePort;
    }

    public List<AddressSearchResponse> searchByStreet(String street) {
        if (street == null || street.isBlank()) {
            throw new IllegalArgumentException("Street query must not be blank");
        }

        List<BuildingAddress> matches =
                buildingAddressPersistencePort.findTop20ByStreetContainingIgnoreCase(street.trim());

        return matches.stream()
                .map(this::toResponse)
                .toList();
    }

    private AddressSearchResponse toResponse(BuildingAddress address) {
        return new AddressSearchResponse(
                address.getStreet(),
                address.getHouseNumber(),
                address.getZipCode(),
                address.getCity()
        );
    }
}