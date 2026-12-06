package com.complaint.system.dao;

import com.complaint.system.dto.ComplaintDTO;
import com.complaint.system.model.Complaint;

import java.util.List;

public interface ComplaintDAO {
    boolean submitComplaint(Complaint complaint);
    boolean submitComplaintWithNotes(Complaint complaint);
    boolean submitComplaintWithNotes(String description, String department, String priority, int userId, String notes);

    List<ComplaintDTO> getAllComplaints();
    ComplaintDTO getComplaintById(int id);
    List<ComplaintDTO> findByDepartment(String department);
    List<ComplaintDTO> findByUserId(int userId);
    List<ComplaintDTO> filterComplaints(String query);
    List<ComplaintDTO> filterComplaints(String department, String priority, String status, String searchTerm);

    boolean updateStatus(int id, String status);
    boolean updateNotes(int id, String notes);
    boolean deleteComplaint(int id);
}