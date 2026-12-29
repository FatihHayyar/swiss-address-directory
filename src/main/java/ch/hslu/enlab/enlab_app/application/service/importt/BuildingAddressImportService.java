package ch.hslu.enlab.enlab_app.application.service.importt;

import ch.hslu.enlab.enlab_app.application.port.in.BuildingAddressImportUseCase;
import ch.hslu.enlab.enlab_app.application.port.out.BuildingAddressBatchPersistencePort;
import ch.hslu.enlab.enlab_app.application.port.out.BuildingAddressBatchPersistencePort.BuildingAddressBatchRow;
import ch.hslu.enlab.enlab_app.adapter.out.file.CsvParserService;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class BuildingAddressImportService implements BuildingAddressImportUseCase {

    private static final Logger log = LoggerFactory.getLogger(BuildingAddressImportService.class);
    private static final int BATCH_SIZE = 10_000;

    private final BuildingAddressBatchPersistencePort buildingAddressBatchPersistencePort;
    private final CsvParserService csvParserService;

    public BuildingAddressImportService(
            BuildingAddressBatchPersistencePort buildingAddressBatchPersistencePort,
            CsvParserService csvParserService
    ) {
        this.buildingAddressBatchPersistencePort = buildingAddressBatchPersistencePort;
        this.csvParserService = csvParserService;
    }

    @Transactional
    public int importCsv(Path csvPath) {
        long startNanos = System.nanoTime();

        log.info("Starting optimized building address import from file: {}", csvPath);

        int importedCount = 0;
        int skippedRows = 0;
        List<BuildingAddressBatchRow> batch = new ArrayList<>(BATCH_SIZE);

        try (CSVParser csvParser = csvParserService.parse(csvPath)) {
            validateRequiredHeaders(csvParser);

            log.info("Truncating existing building address data before import");
            buildingAddressBatchPersistencePort.deleteAll();

            for (CSVRecord record : csvParser) {
                try {
                    batch.add(mapRecord(record));

                    if (batch.size() >= BATCH_SIZE) {
                        saveBatch(batch);
                        importedCount += batch.size();
                        log.info("Saved JDBC batch. Total imported so far: {}", importedCount);
                        batch.clear();
                    }
                } catch (Exception ex) {
                    skippedRows++;
                    log.warn("Skipping malformed building address row at record {}: {}",
                            record.getRecordNumber(), ex.getMessage());
                }
            }

            if (!batch.isEmpty()) {
                saveBatch(batch);
                importedCount += batch.size();
                log.info("Saved final JDBC batch. Total imported: {}", importedCount);
                batch.clear();
            }

            logImportPerformance(importedCount, skippedRows, startNanos);
            return importedCount;

        } catch (Exception e) {
            log.error("Optimized building address import failed for file: {}", csvPath, e);
            throw new RuntimeException("Building address import failed: " + e.getMessage(), e);
        }
    }

    private void saveBatch(List<BuildingAddressBatchRow> batch) {
        buildingAddressBatchPersistencePort.saveBatch(batch);
    }

    private BuildingAddressBatchRow mapRecord(CSVRecord record) {
        String street = required(record.get("STN_LABEL"));

        return new BuildingAddressBatchRow(
                parseInteger(record.get("ADR_EGAID")),
                street,
                blankToNull(record.get("ADR_NUMBER")),
                blankToNull(record.get("ZIP_LABEL")),
                blankToNull(record.get("COM_NAME")),
                blankToNull(record.get("COM_CANTON")),
                parseInteger(record.get("COM_FOSNR"))
        );
    }

    private String required(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Required value is missing");
        }
        return value.trim();
    }

    private void validateRequiredHeaders(CSVParser csvParser) {
        List<String> requiredHeaders = List.of(
                "ADR_EGAID",
                "STN_LABEL",
                "ADR_NUMBER",
                "ZIP_LABEL",
                "COM_NAME",
                "COM_CANTON",
                "COM_FOSNR"
        );

        for (String header : requiredHeaders) {
            if (!csvParser.getHeaderMap().containsKey(header)) {
                throw new RuntimeException("Missing required column: " + header);
            }
        }
    }

    private void logImportPerformance(int importedCount, int skippedRows, long startNanos) {
        long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
        double durationSeconds = durationMs / 1000.0;
        long rowsPerSecond = durationSeconds > 0
                ? Math.round(importedCount / durationSeconds)
                : importedCount;

        log.info("Building address import finished successfully. Imported {} rows, skipped {} rows.",
                importedCount, skippedRows);

        log.info(
                "Building address import performance: imported={}, skipped={}, durationMs={}, durationSeconds={}, rowsPerSecond={}",
                importedCount,
                skippedRows,
                durationMs,
                String.format("%.2f", durationSeconds),
                rowsPerSecond
        );
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Integer.parseInt(value.trim());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}