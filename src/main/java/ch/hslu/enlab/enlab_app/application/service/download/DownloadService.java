package ch.hslu.enlab.enlab_app.application.service.download;

import ch.hslu.enlab.enlab_app.application.port.in.DownloadUseCase;
import ch.hslu.enlab.enlab_app.application.port.out.HttpDownloader;
import ch.hslu.enlab.enlab_app.config.DatasetDownloadProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class DownloadService implements DownloadUseCase {

    private static final Logger log = LoggerFactory.getLogger(DownloadService.class);

    private final HttpDownloader httpDownloader;

    public DownloadService(HttpDownloader httpDownloader) {
        this.httpDownloader = httpDownloader;
    }

    public Path downloadAndExtractCsv(DatasetDownloadProperties props) {
        try {
            Path targetDir = Paths.get(props.getDir()).toAbsolutePath().normalize();
            Files.createDirectories(targetDir);

            Path zipPath = targetDir.resolve(props.getFilename()).normalize();
            if (!zipPath.startsWith(targetDir)) {
                throw new IOException("Invalid zip output path: " + zipPath);
            }

            log.info("Starting download from URL: {}", props.getUrl());
            byte[] zipBytes = httpDownloader.download(props.getUrl());

            log.info("Writing ZIP file to: {}", zipPath);
            Files.write(zipPath, zipBytes,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);

            Path csvPath = extractFirstCsv(zipPath, targetDir, props.getCsvFilename());

            Files.deleteIfExists(zipPath);
            log.info("ZIP file deleted after extraction: {}", zipPath);
            log.info("CSV extracted successfully to: {}", csvPath);

            return csvPath;

        } catch (IOException e) {
            log.error("I/O error during download and extraction", e);
            throw new RuntimeException("Download/Extract failed: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error during download and extraction", e);
            throw new RuntimeException("Download/Extract failed: " + e.getMessage(), e);
        }
    }

    private Path extractFirstCsv(Path zipPath, Path targetDir, String configuredCsvFilename) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipPath))) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {

                if (entry.isDirectory()) {
                    continue;
                }

                String entryName = entry.getName();
                if (!entryName.toLowerCase().endsWith(".csv")) {
                    continue;
                }

                String outputName =
                        (configuredCsvFilename != null && !configuredCsvFilename.isBlank())
                                ? configuredCsvFilename
                                : Paths.get(entryName).getFileName().toString();

                Path csvPath = targetDir.resolve(outputName).normalize();

                if (!csvPath.startsWith(targetDir)) {
                    throw new IOException("Invalid zip entry path: " + entryName);
                }

                log.info("Extracting CSV entry '{}' to '{}'", entryName, csvPath);

                try (OutputStream out = Files.newOutputStream(
                        csvPath,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING)) {

                    zis.transferTo(out);
                }

                return csvPath;
            }
        }

        throw new FileNotFoundException("No CSV found inside ZIP: " + zipPath);
    }
}