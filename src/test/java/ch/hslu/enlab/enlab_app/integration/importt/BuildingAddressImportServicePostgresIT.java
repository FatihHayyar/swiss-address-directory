package ch.hslu.enlab.enlab_app.integration.importt;

import ch.hslu.enlab.enlab_app.application.service.importt.BuildingAddressImportService;
import ch.hslu.enlab.enlab_app.domain.repository.BuildingAddressRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@Tag("integration")
class BuildingAddressImportServicePostgresIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("enlab_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.jpa.open-in-view", () -> "false");
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired
    private BuildingAddressImportService buildingAddressImportService;

    @Autowired
    private BuildingAddressRepository buildingAddressRepository;

    @TempDir
    Path tempDir;

    @Test
    void importsBuildingAddressesIntoRealPostgresDatabase() throws Exception {
        Path csvFile = tempDir.resolve("building-addresses.csv");

        String csvContent = """
                ADR_EGAID;STN_LABEL;ADR_NUMBER;ZIP_LABEL;COM_NAME;COM_CANTON;COM_FOSNR
                1001;Bahnhofstrasse;1;6000;Luzern;LU;1061
                1002;Poststrasse;5;8000;Zürich;ZH;261
                """;

        Files.writeString(csvFile, csvContent, StandardCharsets.UTF_8);

        int importedCount = buildingAddressImportService.importCsv(csvFile);

        assertEquals(2, importedCount);
        assertEquals(2, buildingAddressRepository.count());

        assertTrue(buildingAddressRepository.findTop20ByStreetContainingIgnoreCase("Bahnhof").stream()
                .anyMatch(a -> a.getStreet().equals("Bahnhofstrasse")
                        && a.getHouseNumber().equals("1")
                        && a.getZipCode().equals("6000")
                        && a.getCity().equals("Luzern")
                        && a.getCanton().equals("LU")
                        && a.getBfsNr().equals(1061)));
    }

    @Test
    void skipsRowsWithoutStreetName() throws Exception {
        Path csvFile = tempDir.resolve("building-addresses-with-invalid-row.csv");

        String csvContent = """
                ADR_EGAID;STN_LABEL;ADR_NUMBER;ZIP_LABEL;COM_NAME;COM_CANTON;COM_FOSNR
                1001;Bahnhofstrasse;1;6000;Luzern;LU;1061
                1002;;5;8000;Zürich;ZH;261
                """;

        Files.writeString(csvFile, csvContent, StandardCharsets.UTF_8);

        int importedCount = buildingAddressImportService.importCsv(csvFile);

        assertEquals(1, importedCount);
        assertEquals(1, buildingAddressRepository.count());
    }
}