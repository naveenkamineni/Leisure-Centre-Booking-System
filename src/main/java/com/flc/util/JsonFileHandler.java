package com.flc.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class JsonFileHandler {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static <T> T readFromFile(String filePath, Class<T> classType) {
        try (Reader reader = new FileReader(filePath, StandardCharsets.UTF_8)) {
            return gson.fromJson(reader, classType);
        } catch (IOException e) {
            System.err.println("Error reading file: " + filePath);
            e.printStackTrace();
            return null;
        }
    }

    public static <T> boolean writeToFile(String filePath, T object) {
        try (Writer writer = new FileWriter(filePath, StandardCharsets.UTF_8)) {
            gson.toJson(object, writer);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing file: " + filePath);
            e.printStackTrace();
            return false;
        }
    }

    public static String toJsonString(Object object) {
        return gson.toJson(object);
    }

    public static <T> T fromJsonString(String json, Class<T> classType) {
        return gson.fromJson(json, classType);
    }
}
