package ch.hslu.enlab.enlab_app.controller;

import ch.hslu.enlab.enlab_app.application.port.in.AddressSearchUseCase;
import ch.hslu.enlab.enlab_app.application.port.in.BuildingAddressImportUseCase;
import ch.hslu.enlab.enlab_app.application.port.in.DownloadUseCase;
import ch.hslu.enlab.enlab_app.application.port.in.ImportUseCase;
import ch.hslu.enlab.enlab_app.config.DownloadProperties;
import ch.hslu.enlab.enlab_app.dto.response.AddressSearchResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ch.hslu.enlab.enlab_app.adapter.in.web.ImportController.class)
class AddressSearchControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AddressSearchUseCase addressSearchUseCase;

    @MockitoBean
    private DownloadUseCase downloadUseCase;

    @MockitoBean
    private DownloadProperties downloadProperties;

    @MockitoBean
    private ImportUseCase importUseCase;

    @MockitoBean
    private BuildingAddressImportUseCase buildingAddressImportUseCase;

    @Test
    void shouldReturnMatchingAddresses_whenStreetSearchMatches() throws Exception {
        when(addressSearchUseCase.searchByStreet("Bahn")).thenReturn(List.of(
                new AddressSearchResponse("Bahnhofstrasse", "1", "8001", "Zürich"),
                new AddressSearchResponse("Bahnhofplatz", "2", "6003", "Luzern")
        ));

        mockMvc.perform(get("/api/adressen/search")
                        .param("street", "Bahn"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$[0].street").value("Bahnhofstrasse"))
                .andExpect(jsonPath("$[0].houseNumber").value("1"))
                .andExpect(jsonPath("$[0].zipCode").value("8001"))
                .andExpect(jsonPath("$[0].city").value("Zürich"))
                .andExpect(jsonPath("$[1].street").value("Bahnhofplatz"))
                .andExpect(jsonPath("$[1].houseNumber").value("2"))
                .andExpect(jsonPath("$[1].zipCode").value("6003"))
                .andExpect(jsonPath("$[1].city").value("Luzern"));
    }

    @Test
    void shouldReturnEmptyArray_whenNoAddressesMatch() throws Exception {
        when(addressSearchUseCase.searchByStreet("DoesNotExist")).thenReturn(List.of());

        mockMvc.perform(get("/api/adressen/search")
                        .param("street", "DoesNotExist"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(content().json("[]"));
    }
}