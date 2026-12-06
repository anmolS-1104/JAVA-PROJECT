package com.complaint.system.controllers;

import com.complaint.system.dto.ComplaintDTO;
import com.complaint.system.model.Complaint;
import com.complaint.system.model.User;
import com.complaint.system.dao.UserDAO;
import com.complaint.system.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
@CrossOrigin(origins = "*")
public class ComplaintRestController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private UserDAO userDAO;

    private Map<String, String> classifyComplaint(String text) {
        String lower = text != null ? text.toLowerCase() : "";
        Map<String, String> res = new HashMap<>();

        if (lower.contains("salary") || lower.contains("pay") || lower.contains("money") ||
                lower.contains("refund") || lower.contains("billing") || lower.contains("invoice") ||
                lower.contains("deduction") || lower.contains("tax") || lower.contains("bank")) {
            res.put("department", "Finance & Payroll");
            res.put("priority", (lower.contains("fraud") || lower.contains("missing")) ? "HIGH" : "MEDIUM");
            res.put("agent", "Finance Desk - Lead Officer");
            return res;
        }

        if (lower.contains("bug") || lower.contains("virus") || lower.contains("crash") ||
                lower.contains("error") || lower.contains("login") || lower.contains("system") ||
                lower.contains("computer") || lower.contains("network") || lower.contains("server") ||
                lower.contains("software") || lower.contains("not working")) {
            res.put("department", "Technical Support");
            res.put("priority", (lower.contains("virus") || lower.contains("crash") || lower.contains("down")) ? "HIGH" : "MEDIUM");
            res.put("agent", "Tier-2 Technical Engineer");
            return res;
        }

        res.put("department", "Customer Care");
        res.put("priority", lower.contains("urgent") ? "HIGH" : "LOW");
        res.put("agent", "Customer Relations Specialist");
        return res;
    }

    @PostMapping
    public ResponseEntity<?> submitComplaint(@RequestBody ComplaintDTO dto) {
        if (dto.getDescription() == null || dto.getDescription().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Incident description cannot be empty.");
        }

        Map<String, String> routing = classifyComplaint(dto.getDescription());
        String dept = (dto.getDepartment() != null && !dto.getDepartment().trim().isEmpty())
                ? dto.getDepartment() : routing.get("department");
        String priority = (dto.getPriority() != null && !dto.getPriority().trim().isEmpty())
                ? dto.getPriority() : routing.get("priority");

        Complaint complaint = new Complaint();

        // 1. Resolve user ID safely without assuming ID 1 exists
        int resolvedUserId = 0;
        if (dto.getUserId() > 0) {
            resolvedUserId = dto.getUserId();
        } else if (dto.getUserEmail() != null && !dto.getUserEmail().trim().isEmpty()) {
            User user = userDAO.findByEmail(dto.getUserEmail().trim());
            if (user != null) {
                resolvedUserId = user.getId();
            }
        }
        // If no user found, leave as 0 so ComplaintDAOImpl can insert NULL
        complaint.setUserId(resolvedUserId);

        complaint.setDescription(dto.getDescription());
        complaint.setDepartment(dept);
        complaint.setPriority(priority);
        complaint.setStatus("OPEN");

        String assignedAgent = routing.get("agent");
        complaint.setNotes("Assigned: " + assignedAgent);

        boolean isSaved = complaintService.handleNewComplaint(complaint);

        if (isSaved) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("assignedAgent", assignedAgent);
            resp.put("department", dept);
            resp.put("priority", priority);
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to record complaint in database.");
        }
    }

    @GetMapping
    public ResponseEntity<List<ComplaintDTO>> fetchComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getComplaintById(@PathVariable int id) {
        ComplaintDTO complaint = complaintService.getComplaintById(id);
        if (complaint != null) {
            return ResponseEntity.ok(complaint);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Complaint not found.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComplaint(@PathVariable int id) {
        boolean deleted = complaintService.deleteComplaint(id);
        if (deleted) {
            return ResponseEntity.ok("Complaint deleted successfully.");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Complaint not found or could not be deleted.");
    }
}