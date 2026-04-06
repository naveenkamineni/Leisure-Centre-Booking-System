package com.flc.service;

import com.flc.model.Service;
import com.flc.util.JsonFileHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Component
public class ServiceService {

    @Value("${flc.data.path:./data}")
    private String dataPath;

    private static final String SERVICES_FILE = "services.json";

    public List<Service> getAllServices() {
        ensureDataPath();
        String filePath = dataPath + File.separator + SERVICES_FILE;
        File file = new File(filePath);

        if (!file.exists()) {
            return initializeDefaultServices();
        }

        Service[] servicesArray = JsonFileHandler.readFromFile(filePath, Service[].class);
        return servicesArray != null ? new ArrayList<>(List.of(servicesArray)) : new ArrayList<>();
    }

    private List<Service> initializeDefaultServices() {
        List<Service> services = new ArrayList<>();
        
        services.add(new Service("1", "Yoga", "Mind and body wellness", 30.0, "🧘"));
        services.add(new Service("2", "Zumba", "Fun dance fitness", 40.0, "💃"));
        services.add(new Service("3", "Aquacise", "Water-based fitness", 25.0, "🏊"));
        services.add(new Service("4", "Body Fit", "General fitness training", 50.0, "💪"));
        services.add(new Service("5", "Body Blitz", "High-intensity workout", 35.0, "⚡"));
        
        saveServices(services);
        return services;
    }

    public Service getServiceByName(String name) {
        return getAllServices().stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    private void saveServices(List<Service> services) {
        String filePath = dataPath + File.separator + SERVICES_FILE;
        JsonFileHandler.writeToFile(filePath, services);
    }

    private void ensureDataPath() {
        File dir = new File(dataPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
