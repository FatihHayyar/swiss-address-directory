package ch.hslu.enlab.enlab_app.application.service.importt;

import ch.hslu.enlab.enlab_app.application.port.in.ImportUseCase;
import ch.hslu.enlab.enlab_app.application.port.out.TownDirectoryPersistencePort;
import ch.hslu.enlab.enlab_app.domain.entity.Gemeinde;
import ch.hslu.enlab.enlab_app.domain.entity.Ortschaft;
import ch.hslu.enlab.enlab_app.adapter.out.file.CsvParserService;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

@Service
public class TownImportService implements ImportUseCase {

    private static final Logger log = LoggerFactory.getLogger(TownImportService.class);

    private final TownDirectoryPersistencePort townDirectoryPersistencePort;
    private final CsvParserService csvParserService;

    public TownImportService(
            TownDirectoryPersistencePort townDirectoryPersistencePort,
            CsvParserService csvParserService
    ) {
        this.townDirectoryPersistencePort = townDirectoryPersistencePort;
        this.csvParserService = csvParserService;
    }

    @Transactional
    public int importCsv(Path csvPath) {
        log.info("Starting town directory import from file: {}", csvPath);

        Map<Integer, Gemeinde> gemeindenMap = new HashMap<>();
        List<Ortschaft> ortschaften = new ArrayList<>();
        int skippedRows = 0;

        try (CSVParser csvParser = csvParserService.parse(csvPath)) {
            validateRequiredHeaders(csvParser);

            for (CSVRecord record : csvParser) {
                try {
                    processRecord(record, gemeindenMap, ortschaften);
                } catch (Exception ex) {
                    skippedRows++;
                    log.warn("Skipping malformed row at record {}: {}", record.getRecordNumber(), ex.getMessage());
                }
            }

            log.info("Deleting existing town directory data before import");
            townDirectoryPersistencePort.deleteAllTownDirectoryData();

            log.info("Saving {} gemeinden", gemeindenMap.size());
            townDirectoryPersistencePort.saveGemeinden(gemeindenMap.values());

            log.info("Saving {} ortschaften", ortschaften.size());
            townDirectoryPersistencePort.saveOrtschaften(ortschaften);

            log.info("Town directory import finished. Imported {} ortschaften, {} gemeinden, skipped {} rows.",
                    ortschaften.size(), gemeindenMap.size(), skippedRows);

            return ortschaften.size();

        } catch (Exception e) {
            log.error("Town directory import failed for file: {}", csvPath, e);
            throw new RuntimeException("Town directory import failed: " + e.getMessage(), e);
        }
    }

    private void processRecord(CSVRecord record,
                               Map<Integer, Gemeinde> gemeindenMap,
                               List<Ortschaft> ortschaften) {

        Integer bfsNr = parseIntegerRequired(record.get("BFS-Nr"));
        String gemeindename = required(record.get("Gemeindename"));
        String kantonskuerzel = required(record.get("Kantonskürzel"));
        String sprache = required(record.get("Sprache"));

        gemeindenMap.computeIfAbsent(bfsNr, key ->
                new Gemeinde(bfsNr, gemeindename, kantonskuerzel, sprache)
        );

        Ortschaft ortschaft = new Ortschaft();
        ortschaft.setOrtschaftsname(required(record.get("Ortschaftsname")));
        ortschaft.setPlz4(required(record.get("PLZ4")));
        ortschaft.setZusatzziffer(parseIntegerRequired(record.get("Zusatzziffer")));
        ortschaft.setZipId(parseIntegerRequired(record.get("ZIP_ID")));
        ortschaft.setBfsNr(bfsNr);
        ortschaft.setAdressenanteil(blankToNull(record.get("Adressenanteil")));
        ortschaft.setOstkoordinate(parseBigDecimalRequired(record.get("E")));
        ortschaft.setNordkoordinate(parseBigDecimalRequired(record.get("N")));
        ortschaft.setGueltigAb(LocalDate.parse(required(record.get("Validity"))));

        ortschaften.add(ortschaft);
    }

    private void validateRequiredHeaders(CSVParser csvParser) {
        List<String> requiredHeaders = List.of(
                "Ortschaftsname",
                "PLZ4",
                "Zusatzziffer",
                "ZIP_ID",
                "Gemeindename",
                "BFS-Nr",
                "Kantonskürzel",
                "Adressenanteil",
                "E",
                "N",
                "Sprache",
                "Validity"
        );

        for (String header : requiredHeaders) {
            if (!csvParser.getHeaderMap().containsKey(header)) {
                throw new RuntimeException("Missing required column: " + header);
            }
        }
    }

    private String required(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Required value is missing");
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private Integer parseIntegerRequired(String value) {
        return Integer.parseInt(required(value));
    }

    private BigDecimal parseBigDecimalRequired(String value) {
        return new BigDecimal(required(value));
    }
}