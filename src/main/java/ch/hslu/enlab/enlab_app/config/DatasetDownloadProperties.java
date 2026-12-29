package ch.hslu.enlab.enlab_app.config;

import java.nio.file.Path;
import java.nio.file.Paths;

public class DatasetDownloadProperties {

    private String url;
    private String dir;
    private String filename;
    private String csvFilename = "";

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getCsvFilename() {
        return csvFilename;
    }

    public void setCsvFilename(String csvFilename) {
        this.csvFilename = csvFilename;
    }

    public Path resolveCsvPath() {
        return Paths.get(dir).toAbsolutePath().normalize().resolve(csvFilename).normalize();
    }
}