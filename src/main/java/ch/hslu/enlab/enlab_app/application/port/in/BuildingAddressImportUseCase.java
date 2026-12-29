package ch.hslu.enlab.enlab_app.application.port.in;

import java.nio.file.Path;

public interface BuildingAddressImportUseCase {

    int importCsv(Path csvPath);

}