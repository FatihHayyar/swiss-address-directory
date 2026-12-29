package ch.hslu.enlab.enlab_app.integration.download;

import ch.hslu.enlab.enlab_app.config.DatasetDownloadProperties;
import ch.hslu.enlab.enlab_app.application.service.download.DownloadService;
import ch.hslu.enlab.enlab_app.adapter.out.http.RestTemplateDownloader;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class DownloadServiceHttpIT {

    private MockWebServer server;
    private Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        server = new MockWebServer();
        server.start();
        tempDir = Files.createTempDirectory("enlab-http-test-");
    }

    @AfterEach
    void tearDown() throws Exception {
        if (server != null) {
            server.shutdown();
        }
        if (Files.exists(tempDir)) {
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (Exception ignored) {
                        }
                    });
        }
    }

    @Test
    void downloadsZipViaHttpAndExtractsCsv() throws Exception {
        byte[] zipBytes = createZipWithOneCsv("test.csv", "a;b\n1;2\n");

        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/zip")
                .setBody(new okio.Buffer().write(zipBytes)));

        String url = server.url("/file.zip").toString();

        DatasetDownloadProperties props = new DatasetDownloadProperties();
        props.setUrl(url);
        props.setDir(tempDir.toString());
        props.setFilename("download.zip");
        props.setCsvFilename("out.csv");

        DownloadService service = new DownloadService(
                new RestTemplateDownloader(new RestTemplate())
        );

        Path csv = service.downloadAndExtractCsv(props);

        assertTrue(Files.exists(csv));
        assertEquals("a;b\n1;2\n", Files.readString(csv, StandardCharsets.UTF_8));
        assertFalse(Files.exists(tempDir.resolve("download.zip")));
    }

    private static byte[] createZipWithOneCsv(String entryName, String csvContent) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
            zos.putNextEntry(new ZipEntry(entryName));
            zos.write(csvContent.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        return baos.toByteArray();
    }
}