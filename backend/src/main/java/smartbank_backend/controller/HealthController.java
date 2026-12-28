package smartbank_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    //inject service

    // invoke service

    @GetMapping("/api/health")
    public String healthCheck() {
        return "SmartBank AI is running successfully!";
    }
}
