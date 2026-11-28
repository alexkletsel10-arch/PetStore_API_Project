package com.petstore.core.utils;

import org.testng.annotations.DataProvider;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class DataProviders {

    @DataProvider(name = "invalidPetIds")
    public static Iterator<Object[]> invalidPetIds() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/invalidPetIds.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while (line != null) {
                String[] split = line.split(",", -1);

                if (!split[0].isBlank()) {
                    list.add(new Object[]{split[0]});
                }

                line = reader.readLine();
            }
        } catch (FileNotFoundException exception) {
            throw new IOException("Could not open test data CSV: " + file, exception);
        }

        if (list.isEmpty()) {
            throw new IOException("No test data found in CSV: " + file);
        }

        return list.iterator();
    }

    @DataProvider(name = "invalidPetStatuses")
    public static Iterator<Object[]> invalidPetStatuses() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/invalidPetStatuses.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while (line != null) {
                String[] split = line.split(",", -1);
                list.add(new Object[]{split[0]});
                line = reader.readLine();
            }
        }

        return list.iterator();
    }
    @DataProvider(name = "invalidPetFormData")
    public static Iterator<Object[]> invalidPetFormData() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/invalidPetFormData.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while (line != null) {
                String[] split = line.split(",", -1);
                list.add(new Object[]{split[0], split[1]});
                line = reader.readLine();
            }
        }

        return list.iterator();
    }

    @DataProvider(name = "invalidOrderData")
    public static Iterator<Object[]> invalidOrderData() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/invalidOrderData.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String fileName = reader.readLine();

            while (fileName != null) {
                File bodyFile = new File(file.getParentFile(), fileName);
                try (BufferedReader bodyReader = new BufferedReader(new FileReader(bodyFile))) {
                    StringBuilder body = new StringBuilder();
                    char[] buffer = new char[1024];
                    int length;
                    while ((length = bodyReader.read(buffer)) != -1) {
                        body.append(buffer, 0, length);
                    }
                    list.add(new Object[]{body.toString()});
                }
                fileName = reader.readLine();
            }
        }

        return list.iterator();
    }
}
