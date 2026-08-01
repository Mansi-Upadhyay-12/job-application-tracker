import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApplicationDAO {

    // CREATE
    public void addApplication(Application app) {
        String sql = "INSERT INTO applications (company_name, job_title, application_date, deadline, job_link, notes) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, app.getCompanyName());
            ps.setString(2, app.getJobTitle());
            ps.setDate(3, Date.valueOf(app.getApplicationDate()));
            ps.setDate(4, app.getDeadline() != null ? Date.valueOf(app.getDeadline()) : null);
            ps.setString(5, app.getJobLink());
            ps.setString(6, app.getNotes());

            int rows = ps.executeUpdate();
            System.out.println(rows + " application(s) added.");
        } catch (SQLException e) {
            System.err.println("Error adding application: " + e.getMessage());
        }
    }

    // READ - all applications
    public List<Application> getAllApplications() {
        List<Application> apps = new ArrayList<>();
        String sql = "SELECT * FROM applications ORDER BY application_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                apps.add(mapRowToApplication(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching applications: " + e.getMessage());
        }
        return apps;
    }

    // READ - filter by status
    public List<Application> getApplicationsByStatus(String status) {
        List<Application> apps = new ArrayList<>();
        String sql = "SELECT * FROM applications WHERE status = ? ORDER BY application_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    apps.add(mapRowToApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching applications by status: " + e.getMessage());
        }
        return apps;
    }

    // READ - deadlines coming up within N days (uses SQL date arithmetic)
    public List<Application> getUpcomingDeadlines(int withinDays) {
        List<Application> apps = new ArrayList<>();
        String sql = "SELECT * FROM applications WHERE deadline IS NOT NULL " +
                     "AND deadline BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY) " +
                     "AND status NOT IN ('Rejected', 'Withdrawn') " +
                     "ORDER BY deadline ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, withinDays);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    apps.add(mapRowToApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching upcoming deadlines: " + e.getMessage());
        }
        return apps;
    }

    // UPDATE - change status, and log the change into status_history
    public void updateStatus(int applicationId, String newStatus) {
        String getOldStatusSql = "SELECT status FROM applications WHERE application_id = ?";
        String updateSql = "UPDATE applications SET status = ? WHERE application_id = ?";
        String historySql = "INSERT INTO status_history (application_id, old_status, new_status) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            String oldStatus = null;

            try (PreparedStatement getPs = conn.prepareStatement(getOldStatusSql)) {
                getPs.setInt(1, applicationId);
                try (ResultSet rs = getPs.executeQuery()) {
                    if (rs.next()) {
                        oldStatus = rs.getString("status");
                    }
                }
            }

            try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                updatePs.setString(1, newStatus);
                updatePs.setInt(2, applicationId);
                updatePs.executeUpdate();
            }

            try (PreparedStatement historyPs = conn.prepareStatement(historySql)) {
                historyPs.setInt(1, applicationId);
                historyPs.setString(2, oldStatus);
                historyPs.setString(3, newStatus);
                historyPs.executeUpdate();
            }

            conn.commit();
            System.out.println("Status updated from '" + oldStatus + "' to '" + newStatus + "'.");
        } catch (SQLException e) {
            System.err.println("Error updating status: " + e.getMessage());
        }
    }

    // DELETE
    public void deleteApplication(int applicationId) {
        String sql = "DELETE FROM applications WHERE application_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, applicationId);
            int rows = ps.executeUpdate();
            System.out.println(rows + " application(s) deleted.");
        } catch (SQLException e) {
            System.err.println("Error deleting application: " + e.getMessage());
        }
    }

    // ANALYTICS - count of applications grouped by status
    public Map<String, Integer> getStatusSummary() {
        Map<String, Integer> summary = new LinkedHashMap<>();
        String sql = "SELECT status, COUNT(*) AS total FROM applications GROUP BY status ORDER BY total DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                summary.put(rs.getString("status"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching status summary: " + e.getMessage());
        }
        return summary;
    }

    private Application mapRowToApplication(ResultSet rs) throws SQLException {
        Date deadlineSql = rs.getDate("deadline");
        return new Application(
                rs.getInt("application_id"),
                rs.getString("company_name"),
                rs.getString("job_title"),
                rs.getDate("application_date").toLocalDate(),
                deadlineSql != null ? deadlineSql.toLocalDate() : null,
                rs.getString("status"),
                rs.getString("job_link"),
                rs.getString("notes")
        );
    }
}
