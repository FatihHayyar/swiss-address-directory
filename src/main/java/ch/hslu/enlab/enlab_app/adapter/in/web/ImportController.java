package ch.hslu.enlab.enlab_app.adapter.in.web;

import ch.hslu.enlab.enlab_app.config.DatasetDownloadProperties;
import ch.hslu.enlab.enlab_app.config.DownloadProperties;
import ch.hslu.enlab.enlab_app.dto.response.AddressSearchResponse;
import ch.hslu.enlab.enlab_app.dto.response.DownloadResponse;
import ch.hslu.enlab.enlab_app.dto.response.ImportResponse;
import ch.hslu.enlab.enlab_app.application.port.in.AddressSearchUseCase;
import ch.hslu.enlab.enlab_app.application.port.in.BuildingAddressImportUseCase;
import ch.hslu.enlab.enlab_app.application.port.in.DownloadUseCase;
import ch.hslu.enlab.enlab_app.application.port.in.ImportUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ImportController {

    private static final Logger log = LoggerFactory.getLogger(ImportController.class);
    private final DownloadUseCase downloadUseCase;
    private final DownloadProperties downloadProperties;
    private final ImportUseCase importUseCase;
    private final BuildingAddressImportUseCase buildingAddressImportUseCase;
    private final AddressSearchUseCase addressSearchUseCase;

    public ImportController(
            DownloadUseCase downloadUseCase,
            DownloadProperties downloadProperties,
            ImportUseCase importUseCase,
            BuildingAddressImportUseCase buildingAddressImportUseCase,
            AddressSearchUseCase addressSearchUseCase
    ) {
        this.downloadUseCase = downloadUseCase;
        this.downloadProperties = downloadProperties;
        this.importUseCase = importUseCase;
        this.buildingAddressImportUseCase = buildingAddressImportUseCase;
        this.addressSearchUseCase = addressSearchUseCase;
    }

    @PostMapping("/ortsverzeichnis/download")
    public ResponseEntity<DownloadResponse> downloadTownDirectory() {
        log.info("POST /api/ortsverzeichnis/download called");
        Path csv = downloadUseCase.downloadAndExtractCsv(downloadProperties.getTown());
        return ResponseEntity.ok(new DownloadResponse("Town CSV extracted", csv.toString()));
    }

    @PostMapping("/ortsverzeichnis/import")
    public ResponseEntity<ImportResponse> importTownDirectory() {
        log.info("POST /api/ortsverzeichnis/import called");
        DatasetDownloadProperties props = downloadProperties.getTown();
        Path csv = props.resolveCsvPath();

        if (!Files.exists(csv)) {
            throw new RuntimeException("Town CSV file not found: " + csv);
        }

        int importedCount = importUseCase.importCsv(csv);
        return ResponseEntity.ok(new ImportResponse("Town import successful", importedCount, csv.toString()));
    }

    @PostMapping("/ortsverzeichnis/download-and-import")
    public ResponseEntity<ImportResponse> downloadAndImportTownDirectory() {
        log.info("POST /api/ortsverzeichnis/download-and-import called");
        Path csv = downloadUseCase.downloadAndExtractCsv(downloadProperties.getTown());
        int importedCount = importUseCase.importCsv(csv);
        return ResponseEntity.ok(new ImportResponse("Town download and import successful", importedCount, csv.toString()));
    }

    @PostMapping("/gebaudeadressen/download")
    public ResponseEntity<DownloadResponse> downloadBuildingAddresses() {
        log.info("POST /api/gebaudeadressen/download called");
        Path csv = downloadUseCase.downloadAndExtractCsv(downloadProperties.getBuildingAddress());
        return ResponseEntity.ok(new DownloadResponse("Building address CSV extracted", csv.toString()));
    }

    @PostMapping("/gebaudeadressen/import")
    public ResponseEntity<ImportResponse> importBuildingAddresses() {
        log.info("POST /api/gebaudeadressen/import called");
        DatasetDownloadProperties props = downloadProperties.getBuildingAddress();
        Path csv = props.resolveCsvPath();

        if (!Files.exists(csv)) {
            throw new RuntimeException("Building address CSV file not found: " + csv);
        }

        int importedCount = buildingAddressImportUseCase.importCsv(csv);
        return ResponseEntity.ok(new ImportResponse("Building address import successful", importedCount, csv.toString()));
    }

    @PostMapping("/gebaudeadressen/download-and-import")
    public ResponseEntity<ImportResponse> downloadAndImportBuildingAddresses() {
        log.info("POST /api/gebaudeadressen/download-and-import called");
        Path csv = downloadUseCase.downloadAndExtractCsv(downloadProperties.getBuildingAddress());
        int importedCount = buildingAddressImportUseCase.importCsv(csv);
        return ResponseEntity.ok(new ImportResponse("Building address download and import successful", importedCount, csv.toString()));
    }
    @GetMapping("/adressen/search")
    public ResponseEntity<List<AddressSearchResponse>> searchAddresses(@RequestParam("street") String street) {
        log.info("GET /api/adressen/search called with street={}", street);
        return ResponseEntity.ok(addressSearchUseCase.searchByStreet(street));
    }
}