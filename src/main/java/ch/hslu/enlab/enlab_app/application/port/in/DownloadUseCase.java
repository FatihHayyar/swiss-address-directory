package ch.hslu.enlab.enlab_app.application.port.in;

import ch.hslu.enlab.enlab_app.config.DatasetDownloadProperties;

import java.nio.file.Path;

public interface DownloadUseCase {

    Path downloadAndExtractCsv(DatasetDownloadProperties properties);

}