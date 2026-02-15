package in.orcas.controller;

import in.orcas.entity.Email;
import in.orcas.repository.EmailRepository;
import in.orcas.service.EmailProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/emails")
@CrossOrigin(origins = "*")
public class EmailController {

    @Autowired
    private EmailRepository emailRepository;

    @Autowired
    private EmailProcessingService emailProcessingService;

    @GetMapping
    public ResponseEntity<List<Email>> getAllEmails() {
        return ResponseEntity.ok(emailRepository.findAllByOrderByReceivedDateDesc());
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", emailRepository.count());
        stats.put("sent", emailRepository.countByStatus("SENT"));
        stats.put("failed", emailRepository.countByStatus("FAILED"));
        stats.put("pending", emailRepository.countByStatus("PENDING"));
        stats.put("technical", emailRepository.countByDepartment("TECHNICAL"));
        stats.put("financial", emailRepository.countByDepartment("FINANCIAL"));
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Email> getEmailById(@PathVariable Long id) {
        return emailRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/reprocess")
    public ResponseEntity<Map<String, String>> reprocessEmail(@PathVariable Long id) {
        try {
            emailProcessingService.manualProcessEmail(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Email reprocessed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Email>> getEmailsByStatus(@PathVariable String status) {
        return ResponseEntity.ok(emailRepository.findByStatus(status.toUpperCase()));
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<Email>> getEmailsByDepartment(@PathVariable String department) {
        return ResponseEntity.ok(emailRepository.findByDepartment(department.toUpperCase()));
    }
}
