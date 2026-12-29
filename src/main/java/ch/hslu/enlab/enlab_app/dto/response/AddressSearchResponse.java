package ch.hslu.enlab.enlab_app.dto.response;

public record AddressSearchResponse(
        String street,
        String houseNumber,
        String zipCode,
        String city
) {
}