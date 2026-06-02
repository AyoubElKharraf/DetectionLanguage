package com.langdetect.data;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

public class DatasetLoader {
    private static final String DATASET_PATH = "dataset.csv";

    public static List<String[]> readCsv(String path) throws Exception {
        List<String[]> rows = new ArrayList<>();
        InputStream is = DatasetLoader.class.getClassLoader().getResourceAsStream(path);
        
        if (is == null) {
            throw new IllegalArgumentException("Dataset not found: " + path);
        }

        try (InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            
            for (CSVRecord record : csvParser) {
                String text = record.get("Text").trim();
                String language = record.get("Language").trim();
                if (!text.isEmpty() && !language.isEmpty()) {
                    rows.add(new String[]{text, language});
                }
            }
        }
        return rows;
    }

    public static void main(String[] args) throws Exception {
        List<String[]> data = readCsv(DATASET_PATH);
        System.out.println("Total rows: " + data.size());
        System.out.println("\nFirst 5 rows:");
        for (int i = 0; i < Math.min(5, data.size()); i++) {
            System.out.println(data.get(i)[1] + ": " + data.get(i)[0].substring(0, Math.min(50, data.get(i)[0].length())));
        }
    }
}
