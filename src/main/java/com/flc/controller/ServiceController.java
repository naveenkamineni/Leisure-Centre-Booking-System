package com.flc.controller;

import com.flc.model.ApiResponse;
import com.flc.model.Service;
import com.flc.service.ServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@CrossOrigin(origins = "*")
public class ServiceController {

    @Autowired
    private ServiceService serviceService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Service>>> getAllServices() {
        try {
            List<Service> services = serviceService.getAllServices();
            return ResponseEntity.ok(new ApiResponse<>(true, "Services retrieved successfully", services));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving services", e.getMessage()));
        }
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ApiResponse<Service>> getServiceByName(@PathVariable String name) {
        try {
            Service service = serviceService.getServiceByName(name);
            if (service != null) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Service retrieved successfully", service));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Service not found", (Service) null));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving service", e.getMessage()));
        }
    }
}
