package com.petstore.core.utils;

import com.petstore.dto.UserDto;
import org.testng.annotations.DataProvider;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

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

    @DataProvider(name = "invalidOrderIds")
    public static Iterator<Object[]> invalidOrderIds() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/invalidOrderIds.csv");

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

    @DataProvider(name = "validUsers")
    public static Iterator<Object[]> validUsers() throws IOException {
        List<UserDto> users = new ArrayList<>();
        File file = new File("src/test/resources/testdata/validUsers.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while (line != null) {
                String[] split = line.split(",", -1);

                UserDto user = UserDto.builder()
                        .id(ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE))
                        .username(split[0])
                        .firstName(split[1])
                        .lastName(split[2])
                        .email(split[3])
                        .password(split[4])
                        .phone(split[5])
                        .userStatus(Integer.parseInt(split[6]))
                        .build();
                users.add(user);

                line = reader.readLine();
            }
        }

        List<Object[]> list = new ArrayList<>();
        list.add(new Object[]{users.toArray(new UserDto[0])});
        return list.iterator();
    }

    @DataProvider(name = "validUser")
    public static Iterator<Object[]> validUser() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/validUsers.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            // A unique suffix is added to the username so the test user does not clash
            // with users created by other people on the shared public Petstore server
            while (line != null) {
                String[] split = line.split(",", -1);

                UserDto user = UserDto.builder()
                        .id(ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE))
                        .username(split[0] + System.currentTimeMillis())
                        .firstName(split[1])
                        .lastName(split[2])
                        .email(split[3])
                        .password(split[4])
                        .phone(split[5])
                        .userStatus(Integer.parseInt(split[6]))
                        .build();
                list.add(new Object[]{user});

                line = reader.readLine();
            }
        }

        return list.iterator();
    }

    @DataProvider(name = "nonExistingUsernames")
    public static Iterator<Object[]> nonExistingUsernames() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/nonExistingUsernames.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while (line != null) {
                String[] split = line.split(",", -1);

                if (!split[0].isBlank()) {
                    list.add(new Object[]{split[0]});
                }

                line = reader.readLine();
            }
        }

        return list.iterator();
    }

    @DataProvider(name = "updateUser")
    public static Iterator<Object[]> updateUser() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/updateUsers.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while (line != null) {
                String[] split = line.split(",", -1);
                list.add(new Object[]{split[0], split[1], split[2], split[3], split[4], split[5], Integer.parseInt(split[6])});
                line = reader.readLine();
            }
        }

        return list.iterator();
    }

    @DataProvider(name = "updateNonExistingUser")
    public static Iterator<Object[]> updateNonExistingUser() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/updateNonExistingUsers.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while (line != null) {
                String[] split = line.split(",", -1);
                list.add(new Object[]{split[0], split[1], split[2]});
                line = reader.readLine();
            }
        }

        return list.iterator();
    }

    @DataProvider(name = "loginUser")
    public static Iterator<Object[]> loginUser() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/loginUsers.csv");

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

    @DataProvider(name = "invalidLoginUser")
    public static Iterator<Object[]> invalidLoginUser() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/invalidLoginUsers.csv");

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

    @DataProvider(name = "deleteUser")
    public static Iterator<Object[]> deleteUser() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/deleteUsers.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while (line != null) {
                String[] split = line.split(",", -1);
                list.add(new Object[]{split[0], split[1], split[2], split[3], split[4], split[5], Integer.parseInt(split[6])});
                line = reader.readLine();
            }
        }

        return list.iterator();
    }

    @DataProvider(name = "invalidDeleteUsernames")
    public static Iterator<Object[]> invalidDeleteUsernames() throws IOException {
        List<Object[]> list = new ArrayList<>();
        File file = new File("src/test/resources/testdata/invalidDeleteUsernames.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while (line != null) {
                list.add(new Object[]{line});
                line = reader.readLine();
            }
        }

        return list.iterator();
    }
}
