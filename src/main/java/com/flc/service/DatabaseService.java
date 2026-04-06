package com.flc.service;

import com.flc.model.Booking;
import com.flc.model.Database;
import com.flc.model.Slot;
import com.flc.util.JsonFileHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class DatabaseService {

    @Value("${flc.data.path:./data}")
    private String dataPath;

    private static final String DATABASE_FILE = "database.json";
    private static final String BOOKINGS_FILE = "bookings.json";
    private static final String SLOTS_FILE = "slots.json";

    public Database loadDatabase() {
        ensureDataPath();
        String databasePath = dataPath + File.separator + DATABASE_FILE;
        File databaseFile = new File(databasePath);

        Database database = null;
        if (databaseFile.exists()) {
            database = JsonFileHandler.readFromFile(databasePath, Database.class);
        }

        if (database == null) {
            database = new Database();
            migrateLegacyBookings(database);
            migrateLegacySlots(database);
            saveDatabase(database);
            cleanupLegacyFiles();
        }

        if (database.getBookings() == null) {
            database.setBookings(new ArrayList<>());
        }
        if (database.getSlots() == null) {
            database.setSlots(new ArrayList<>());
        }

        return database;
    }

    public void saveDatabase(Database database) {
        ensureDataPath();
        String databasePath = dataPath + File.separator + DATABASE_FILE;
        boolean success = JsonFileHandler.writeToFile(databasePath, database);
        System.out.println("DatabaseService: saveDatabase() -> " + databasePath + ", success=" + success + ", bookings=" + (database.getBookings() != null ? database.getBookings().size() : 0) + ", slots=" + (database.getSlots() != null ? database.getSlots().size() : 0));
    }

    private void migrateLegacyBookings(Database database) {
        String bookingsPath = dataPath + File.separator + BOOKINGS_FILE;
        File file = new File(bookingsPath);
        if (!file.exists()) {
            return;
        }

        Booking[] legacyBookings = JsonFileHandler.readFromFile(bookingsPath, Booking[].class);
        if (legacyBookings != null) {
            database.setBookings(new ArrayList<>(List.of(legacyBookings)));
        }
    }

    private void migrateLegacySlots(Database database) {
        String slotsPath = dataPath + File.separator + SLOTS_FILE;
        File file = new File(slotsPath);
        if (!file.exists()) {
            return;
        }

        Slot[] legacySlots = JsonFileHandler.readFromFile(slotsPath, Slot[].class);
        if (legacySlots != null) {
            database.setSlots(new ArrayList<>(List.of(legacySlots)));
        }
    }

    private void cleanupLegacyFiles() {
        deleteFileIfExists(dataPath + File.separator + BOOKINGS_FILE);
        deleteFileIfExists(dataPath + File.separator + SLOTS_FILE);
    }

    private void deleteFileIfExists(String path) {
        File file = new File(path);
        if (file.exists() && !file.isDirectory()) {
            file.delete();
        }
    }

    private void ensureDataPath() {
        File dir = new File(dataPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
