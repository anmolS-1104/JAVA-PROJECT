package com.complaint.system.dao;

import com.complaint.system.dto.ComplaintDTO;
import com.complaint.system.model.Complaint;
import com.complaint.system.util.DBConnection;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ComplaintDAOImpl implements ComplaintDAO {

    @Override
    public boolean submitComplaint(Complaint complaint) {
        return submitComplaintWithNotes(complaint);
    }

    @Override
    public boolean submitComplaintWithNotes(Complaint complaint) {
        String sql = "INSERT INTO complaints (user_id, description, department, priority, status, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (complaint.getUserId() > 0) {
                pstmt.setInt(1, complaint.getUserId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }

            pstmt.setString(2, complaint.getDescription());
            pstmt.setString(3, complaint.getDepartment());
            pstmt.setString(4, complaint.getPriority());
            pstmt.setString(5, complaint.getStatus() != null ? complaint.getStatus() : "OPEN");
            pstmt.setString(6, complaint.getNotes() != null ? complaint.getNotes() : "Under Review");

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        complaint.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("SQL Insert Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean submitComplaintWithNotes(String description, String department, String priority, int userId, String notes) {
        Complaint complaint = new Complaint();
        complaint.setDescription(description);
        complaint.setDepartment(department);
        complaint.setPriority(priority);
        complaint.setUserId(userId);
        complaint.setNotes(notes);
        complaint.setStatus("OPEN");
        return submitComplaintWithNotes(complaint);
    }

    private ComplaintDTO mapResultSetToDTO(ResultSet rs) throws SQLException {
        ComplaintDTO dto = new ComplaintDTO();
        dto.setId(rs.getInt("id"));
        dto.setUserId(rs.getInt("user_id"));
        dto.setDescription(rs.getString("description"));
        dto.setDepartment(rs.getString("department"));
        dto.setPriority(rs.getString("priority"));
        dto.setStatus(rs.getString("status"));
        dto.setNotes(rs.getString("notes"));
        return dto;
    }

    @Override
    public List<ComplaintDTO> getAllComplaints() {
        List<ComplaintDTO> list = new ArrayList<>();
        String sql = "SELECT id, user_id, description, department, priority, status, notes FROM complaints ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToDTO(rs));
            }
        } catch (SQLException e) {
            System.err.println("SQL Fetch Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public ComplaintDTO getComplaintById(int id) {
        String sql = "SELECT id, user_id, description, department, priority, status, notes FROM complaints WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDTO(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Fetch by ID Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<ComplaintDTO> findByDepartment(String department) {
        List<ComplaintDTO> list = new ArrayList<>();
        String sql = "SELECT id, user_id, description, department, priority, status, notes FROM complaints WHERE department = ? ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, department);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToDTO(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Fetch by Department Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<ComplaintDTO> findByUserId(int userId) {
        List<ComplaintDTO> list = new ArrayList<>();
        String sql = "SELECT id, user_id, description, department, priority, status, notes FROM complaints WHERE user_id = ? ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToDTO(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Fetch by User ID Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<ComplaintDTO> filterComplaints(String query) {
        List<ComplaintDTO> list = new ArrayList<>();
        String sql = "SELECT id, user_id, description, department, priority, status, notes FROM complaints " +
                "WHERE description LIKE ? OR department LIKE ? OR status LIKE ? ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String term = "%" + (query != null ? query.trim() : "") + "%";
            pstmt.setString(1, term);
            pstmt.setString(2, term);
            pstmt.setString(3, term);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToDTO(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Filter Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // Resolves: filterComplaints(String, String, String, String)
    @Override
    public List<ComplaintDTO> filterComplaints(String department, String priority, String status, String searchTerm) {
        List<ComplaintDTO> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT id, user_id, description, department, priority, status, notes FROM complaints WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (department != null && !department.trim().isEmpty() && !department.equalsIgnoreCase("ALL")) {
            sql.append(" AND department = ?");
            params.add(department.trim());
        }
        if (priority != null && !priority.trim().isEmpty() && !priority.equalsIgnoreCase("ALL")) {
            sql.append(" AND priority = ?");
            params.add(priority.trim());
        }
        if (status != null && !status.trim().isEmpty() && !status.equalsIgnoreCase("ALL")) {
            sql.append(" AND status = ?");
            params.add(status.trim());
        }
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            sql.append(" AND (description LIKE ? OR notes LIKE ?)");
            String term = "%" + searchTerm.trim() + "%";
            params.add(term);
            params.add(term);
        }

        sql.append(" ORDER BY id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToDTO(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Multi-Filter Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE complaints SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Update Status Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean updateNotes(int id, String notes) {
        String sql = "UPDATE complaints SET notes = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, notes);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Update Notes Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteComplaint(int id) {
        String sql = "DELETE FROM complaints WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Delete Failed: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}