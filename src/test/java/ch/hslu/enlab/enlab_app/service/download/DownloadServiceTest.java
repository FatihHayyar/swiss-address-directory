package ch.hslu.enlab.enlab_app.service.download;

import ch.hslu.enlab.enlab_app.application.service.download.DownloadService;
import ch.hslu.enlab.enlab_app.config.DatasetDownloadProperties;
import ch.hslu.enlab.enlab_app.application.port.out.HttpDownloader;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class DownloadServiceTest {

    private Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        tempDir = Files.createTempDirectory("enlab-download-test-");
    }

    @AfterEach
    void tearDown() throws Exception {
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

    private DatasetDownloadProperties baseProps() {
        DatasetDownloadProperties props = new DatasetDownloadProperties();
        props.setUrl("http://does-not-matter.test/file.zip");
        props.setDir(tempDir.toString());
        props.setFilename("download.zip");
        props.setCsvFilename("");
        return props;
    }

    @Test
    void downloadsZipAndExtractsCsv_overwritesExistingCsv() throws Exception {
        byte[] zipBytes1 = createZipWithOneCsv("test.csv", "a;b\n1;2\n");
        FakeHttpDownloader downloader = new FakeHttpDownloader(zipBytes1);

        DatasetDownloadProperties props = baseProps();
        props.setCsvFilename("out.csv");

        DownloadService service = new DownloadService(downloader);

        Path csv1 = service.downloadAndExtractCsv(props);
        assertTrue(Files.exists(csv1));
        assertEquals("a;b\n1;2\n", Files.readString(csv1, StandardCharsets.UTF_8));
        assertFalse(Files.exists(tempDir.resolve("download.zip")));

        byte[] zipBytes2 = createZipWithOneCsv("test.csv", "a;b\n9;8\n");
        downloader.setNextResponse(zipBytes2);

        Path csv2 = service.downloadAndExtractCsv(props);
        assertEquals(csv1, csv2);
        assertEquals("a;b\n9;8\n", Files.readString(csv2, StandardCharsets.UTF_8));
    }

    @Test
    void throwsIfZipContainsNoCsv() throws Exception {
        byte[] zipBytes = createZipWithOneEntry("readme.txt", "hello");

        DatasetDownloadProperties props = baseProps();
        DownloadService service = new DownloadService(new FakeHttpDownloader(zipBytes));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.downloadAndExtractCsv(props));

        assertTrue(ex.getMessage().contains("No CSV found"));
    }

    @Test
    void sanitizesZipEntryTraversalToFileName() throws Exception {
        byte[] zipBytes = createZipWithOneCsv("../../evil.csv", "x;y\n1;2\n");

        DatasetDownloadProperties props = baseProps();
        DownloadService service = new DownloadService(new FakeHttpDownloader(zipBytes));

        Path csv = service.downloadAndExtractCsv(props);

        assertTrue(csv.normalize().startsWith(tempDir.normalize()));
        assertEquals("evil.csv", csv.getFileName().toString());
        assertEquals("x;y\n1;2\n", Files.readString(csv, StandardCharsets.UTF_8));
    }

    @Test
    void extractsFirstCsvIfMultipleExist() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
            zos.putNextEntry(new ZipEntry("first.csv"));
            zos.write("a;b\n1;2\n".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry("second.csv"));
            zos.write("a;b\n9;8\n".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }

        byte[] zipBytes = baos.toByteArray();

        DatasetDownloadProperties props = baseProps();
        DownloadService service = new DownloadService(new FakeHttpDownloader(zipBytes));

        Path csv = service.downloadAndExtractCsv(props);

        assertEquals("first.csv", csv.getFileName().toString());
    }

    private static byte[] createZipWithOneCsv(String entryName, String csvContent) throws Exception {
        return createZipWithOneEntry(entryName, csvContent);
    }

    private static byte[] createZipWithOneEntry(String entryName, String content) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
            zos.putNextEntry(new ZipEntry(entryName));
            zos.write(content.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        return baos.toByteArray();
    }

    static class FakeHttpDownloader implements HttpDownloader {
        private byte[] nextResponse;

        FakeHttpDownloader(byte[] firstResponse) {
            this.nextResponse = firstResponse;
        }

        void setNextResponse(byte[] response) {
            this.nextResponse = response;
        }

        @Override
        public byte[] download(String url) {
            return nextResponse;
        }
    }
}