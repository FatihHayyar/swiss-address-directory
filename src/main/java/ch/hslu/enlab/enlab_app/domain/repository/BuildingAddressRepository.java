package ch.hslu.enlab.enlab_app.domain.repository;


import ch.hslu.enlab.enlab_app.domain.entity.BuildingAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BuildingAddressRepository extends JpaRepository<BuildingAddress, Long> {

    List<BuildingAddress> findTop20ByStreetContainingIgnoreCase(String street);
}