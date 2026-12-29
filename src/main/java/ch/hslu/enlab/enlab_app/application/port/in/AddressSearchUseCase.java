package ch.hslu.enlab.enlab_app.application.port.in;

import ch.hslu.enlab.enlab_app.dto.response.AddressSearchResponse;

import java.util.List;

public interface AddressSearchUseCase {

    List<AddressSearchResponse> searchByStreet(String street);

}