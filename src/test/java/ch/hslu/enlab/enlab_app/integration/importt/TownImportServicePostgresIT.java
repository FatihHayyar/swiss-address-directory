package ch.hslu.enlab.enlab_app.integration.importt;

import ch.hslu.enlab.enlab_app.domain.entity.Gemeinde;
import ch.hslu.enlab.enlab_app.domain.entity.Ortschaft;
import ch.hslu.enlab.enlab_app.domain.repository.GemeindeRepository;
import ch.hslu.enlab.enlab_app.domain.repository.OrtschaftRepository;
import ch.hslu.enlab.enlab_app.application.service.importt.TownImportService;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@Tag("integration")
class TownImportServicePostgresIT {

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
    private TownImportService townImportService;

    @Autowired
    private GemeindeRepository gemeindeRepository;

    @Autowired
    private OrtschaftRepository ortschaftRepository;

    @TempDir
    Path tempDir;

    @Test
    void importsCsvIntoRealPostgresDatabase() throws Exception {
        Path csvFile = tempDir.resolve("towns.csv");

        String csvContent = """
                Ortschaftsname;PLZ4;Zusatzziffer;ZIP_ID;Gemeindename;BFS-Nr;Kantonskürzel;Adressenanteil;E;N;Sprache;Validity
                Aarau;5000;0;1001;Aarau;4001;AG;100 %;8.0441;47.3925;de;2008-07-01
                Zürich;8001;0;1002;Zürich;261;ZH;100 %;8.5417;47.3769;de;2008-07-01
                """;

        Files.writeString(csvFile, csvContent, StandardCharsets.UTF_8);

        int importedCount = townImportService.importCsv(csvFile);

        assertEquals(2, importedCount);

        List<Gemeinde> gemeinden = gemeindeRepository.findAll();
        assertEquals(2, gemeinden.size());

        assertTrue(gemeinden.stream().anyMatch(g ->
                g.getBfsNr().equals(4001)
                        && g.getGemeindename().equals("Aarau")
                        && g.getKantonskuerzel().equals("AG")
                        && g.getSprache().equals("de")
        ));

        assertTrue(gemeinden.stream().anyMatch(g ->
                g.getBfsNr().equals(261)
                        && g.getGemeindename().equals("Zürich")
                        && g.getKantonskuerzel().equals("ZH")
                        && g.getSprache().equals("de")
        ));

        List<Ortschaft> ortschaften = ortschaftRepository.findAll();
        assertEquals(2, ortschaften.size());

        assertTrue(ortschaften.stream().anyMatch(o ->
                o.getOrtschaftsname().equals("Aarau")
                        && o.getPlz4().equals("5000")
                        && o.getZipId().equals(1001)
                        && o.getBfsNr().equals(4001)
        ));

        assertTrue(ortschaften.stream().anyMatch(o ->
                o.getOrtschaftsname().equals("Zürich")
                        && o.getPlz4().equals("8001")
                        && o.getZipId().equals(1002)
                        && o.getBfsNr().equals(261)
        ));
    }

    @Test
    void secondImportReplacesExistingData() throws Exception {
        Path csvFile1 = tempDir.resolve("towns1.csv");
        String csvContent1 = """
                Ortschaftsname;PLZ4;Zusatzziffer;ZIP_ID;Gemeindename;BFS-Nr;Kantonskürzel;Adressenanteil;E;N;Sprache;Validity
                Aarau;5000;0;1001;Aarau;4001;AG;100 %;8.0441;47.3925;de;2008-07-01
                """;
        Files.writeString(csvFile1, csvContent1, StandardCharsets.UTF_8);

        int importedCount1 = townImportService.importCsv(csvFile1);
        assertEquals(1, importedCount1);
        assertEquals(1, gemeindeRepository.count());
        assertEquals(1, ortschaftRepository.count());

        Path csvFile2 = tempDir.resolve("towns2.csv");
        String csvContent2 = """
                Ortschaftsname;PLZ4;Zusatzziffer;ZIP_ID;Gemeindename;BFS-Nr;Kantonskürzel;Adressenanteil;E;N;Sprache;Validity
                Bern;3000;0;2001;Bern;351;BE;100 %;7.4474;46.9480;de;2008-07-01
                Zürich;8001;0;2002;Zürich;261;ZH;100 %;8.5417;47.3769;de;2008-07-01
                """;
        Files.writeString(csvFile2, csvContent2, StandardCharsets.UTF_8);

        int importedCount2 = townImportService.importCsv(csvFile2);
        assertEquals(2, importedCount2);
        assertEquals(2, gemeindeRepository.count());
        assertEquals(2, ortschaftRepository.count());

        List<Gemeinde> gemeinden = gemeindeRepository.findAll();
        List<Ortschaft> ortschaften = ortschaftRepository.findAll();

        assertFalse(gemeinden.stream().anyMatch(g -> g.getGemeindename().equals("Aarau")));
        assertTrue(gemeinden.stream().anyMatch(g -> g.getGemeindename().equals("Bern")));
        assertTrue(gemeinden.stream().anyMatch(g -> g.getGemeindename().equals("Zürich")));

        assertFalse(ortschaften.stream().anyMatch(o -> o.getOrtschaftsname().equals("Aarau")));
        assertTrue(ortschaften.stream().anyMatch(o -> o.getOrtschaftsname().equals("Bern")));
        assertTrue(ortschaften.stream().anyMatch(o -> o.getOrtschaftsname().equals("Zürich")));
    }
}