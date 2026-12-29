package ch.hslu.enlab.enlab_app.application.port.in;

import java.nio.file.Path;

public interface ImportUseCase {

    int importCsv(Path csvPath);

}