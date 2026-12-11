package service;

import db.DBConnection;
import model.EmergencyCase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

public class EmergencyService {

    // Get all emergency cases from MySQL
    public ArrayList<EmergencyCase> getAllCases() {

        ArrayList<EmergencyCase> cases = new ArrayList<>();

        String query =
            "SELECT e.case_id, e.patient_id, p.name AS patient_name, " +
            "e.contact, e.location, e.severity, e.description, " +
            "e.status, e.reported_at " +
            "FROM emergency_cases e " +
            "LEFT JOIN patients p ON e.patient_id = p.patient_id " +
            "ORDER BY e.case_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Timestamp timestamp = rs.getTimestamp("reported_at");

                EmergencyCase emergencyCase = new EmergencyCase(
                    rs.getInt("case_id"),
                    rs.getInt("patient_id"),
                    rs.getString("patient_name"),
                    rs.getString("contact"),
                    rs.getString("location"),
                    rs.getString("severity"),
                    rs.getString("description"),
                    rs.getString("status"),
                    timestamp.toLocalDateTime()
                );

                cases.add(emergencyCase);
            }

        } catch (SQLException e) {

            System.out.println(
                "Error fetching emergency cases: " + e.getMessage()
            );
        }

        return cases;
    }


    // Generate next emergency case ID
    public int getNextCaseId() {

        String query =
            "SELECT COALESCE(MAX(case_id), 4000) + 1 AS next_id " +
            "FROM emergency_cases";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("next_id");
            }

        } catch (SQLException e) {

            System.out.println(
                "Error generating case ID: " + e.getMessage()
            );
        }

        return 4001;
    }


    // Add a new emergency case to MySQL
    public boolean addCase(EmergencyCase emergencyCase) {

        String query =
            "INSERT INTO emergency_cases " +
            "(case_id, patient_id, contact, location, severity, " +
            "description, status, reported_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, emergencyCase.getCaseId());
            ps.setInt(2, emergencyCase.getPatientId());
            ps.setString(3, emergencyCase.getContact());
            ps.setString(4, emergencyCase.getLocation());
            ps.setString(5, emergencyCase.getSeverity());
            ps.setString(6, emergencyCase.getDescription());
            ps.setString(7, emergencyCase.getStatus());

            ps.setTimestamp(
                8,
                Timestamp.valueOf(emergencyCase.getReportedAt())
            );

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println(
                    "Emergency case saved in MySQL successfully!"
                );

                return true;
            }

        } catch (SQLException e) {

            System.out.println(
                "Error adding emergency case: " + e.getMessage()
            );
        }

        return false;
    }


    // Update emergency case status
    public boolean updateStatus(int caseId, String status) {

        String query =
            "UPDATE emergency_cases SET status = ? WHERE case_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, status);
            ps.setInt(2, caseId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println(
                    "Emergency case status updated successfully!"
                );

                return true;

            } else {

                System.out.println("Emergency case not found!");
                return false;
            }

        } catch (SQLException e) {

            System.out.println(
                "Error updating emergency status: " + e.getMessage()
            );

            return false;
        }
    }
}