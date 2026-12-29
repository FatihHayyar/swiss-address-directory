package ch.hslu.enlab.enlab_app.controller;

import ch.hslu.enlab.enlab_app.adapter.in.web.ImportController;
import ch.hslu.enlab.enlab_app.config.DatasetDownloadProperties;
import ch.hslu.enlab.enlab_app.config.DownloadProperties;
import ch.hslu.enlab.enlab_app.application.service.search.AddressSearchService;
import ch.hslu.enlab.enlab_app.application.service.importt.BuildingAddressImportService;
import ch.hslu.enlab.enlab_app.application.service.download.DownloadService;
import ch.hslu.enlab.enlab_app.application.service.importt.TownImportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Path;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ImportController.class)
class ImportControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DownloadService downloadService;

    @MockitoBean
    private DownloadProperties downloadProperties;

    @MockitoBean
    private TownImportService townImportService;

    @MockitoBean
    private BuildingAddressImportService buildingAddressImportService;

    @MockitoBean
    private AddressSearchService addressSearchService;

    @Test
    void townDownloadAndImportReturnsJson() throws Exception {
        Path csvPath = Path.of("data", "out.csv");
        DatasetDownloadProperties props = new DatasetDownloadProperties();

        when(downloadProperties.getTown()).thenReturn(props);
        when(downloadService.downloadAndExtractCsv(props)).thenReturn(csvPath);
        when(townImportService.importCsv(csvPath)).thenReturn(42);

        mockMvc.perform(post("/api/ortsverzeichnis/download-and-import"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.message").value("Town download and import successful"))
                .andExpect(jsonPath("$.importedCount").value(42))
                .andExpect(jsonPath("$.path").value(csvPath.toString()));
    }

    @Test
    void townDownloadAndImportReturns500OnDownloadError() throws Exception {
        DatasetDownloadProperties props = new DatasetDownloadProperties();

        when(downloadProperties.getTown()).thenReturn(props);
        when(downloadService.downloadAndExtractCsv(props))
                .thenThrow(new RuntimeException("Import preparation failed"));

        mockMvc.perform(post("/api/ortsverzeichnis/download-and-import"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error")
                        .value(org.hamcrest.Matchers.containsString("Import preparation failed")));
    }

    @Test
    void townDownloadAndImportReturns500WhenImportFails() throws Exception {
        Path csvPath = Path.of("data", "out.csv");
        DatasetDownloadProperties props = new DatasetDownloadProperties();

        when(downloadProperties.getTown()).thenReturn(props);
        when(downloadService.downloadAndExtractCsv(props)).thenReturn(csvPath);
        when(townImportService.importCsv(csvPath))
                .thenThrow(new RuntimeException("Database import failed"));

        mockMvc.perform(post("/api/ortsverzeichnis/download-and-import"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error")
                        .value(org.hamcrest.Matchers.containsString("Database import failed")));
    }

    @Test
    void townDownloadReturnsJson() throws Exception {
        Path csvPath = Path.of("data", "town.csv");
        DatasetDownloadProperties props = new DatasetDownloadProperties();

        when(downloadProperties.getTown()).thenReturn(props);
        when(downloadService.downloadAndExtractCsv(props)).thenReturn(csvPath);

        mockMvc.perform(post("/api/ortsverzeichnis/download"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.message").value("Town CSV extracted"))
                .andExpect(jsonPath("$.path").value(csvPath.toString()));
    }

    @Test
    void buildingAddressDownloadAndImportReturnsJson() throws Exception {
        Path csvPath = Path.of("data", "building-addresses.csv");
        DatasetDownloadProperties props = new DatasetDownloadProperties();

        when(downloadProperties.getBuildingAddress()).thenReturn(props);
        when(downloadService.downloadAndExtractCsv(props)).thenReturn(csvPath);
        when(buildingAddressImportService.importCsv(csvPath)).thenReturn(15);

        mockMvc.perform(post("/api/gebaudeadressen/download-and-import"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.message").value("Building address download and import successful"))
                .andExpect(jsonPath("$.importedCount").value(15))
                .andExpect(jsonPath("$.path").value(csvPath.toString()));
    }
}