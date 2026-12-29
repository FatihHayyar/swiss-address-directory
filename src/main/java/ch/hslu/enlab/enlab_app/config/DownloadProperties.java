package ch.hslu.enlab.enlab_app.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "download")
public class DownloadProperties {

    private DatasetDownloadProperties town = new DatasetDownloadProperties();
    private DatasetDownloadProperties buildingAddress = new DatasetDownloadProperties();

    public DatasetDownloadProperties getTown() {
        return town;
    }

    public void setTown(DatasetDownloadProperties town) {
        this.town = town;
    }

    public DatasetDownloadProperties getBuildingAddress() {
        return buildingAddress;
    }

    public void setBuildingAddress(DatasetDownloadProperties buildingAddress) {
        this.buildingAddress = buildingAddress;
    }
}