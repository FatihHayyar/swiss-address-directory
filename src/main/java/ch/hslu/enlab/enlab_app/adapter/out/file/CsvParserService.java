package ch.hslu.enlab.enlab_app.adapter.out.file;

import org.apache.commons.csv.*;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class CsvParserService {

    public CSVParser parse(Path path) throws Exception {
        BOMInputStream bom = BOMInputStream.builder()
                .setInputStream(Files.newInputStream(path))
                .get();

        Reader reader = new InputStreamReader(bom, StandardCharsets.UTF_8);

        return new CSVParser(reader, CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setDelimiter(';')
                .setTrim(true)
                .build());
    }
}