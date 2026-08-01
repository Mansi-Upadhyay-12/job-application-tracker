import java.time.LocalDate;

public class Application {
    private int applicationId;
    private String companyName;
    private String jobTitle;
    private LocalDate applicationDate;
    private LocalDate deadline;
    private String status;
    private String jobLink;
    private String notes;

    public Application(int applicationId, String companyName, String jobTitle,
                        LocalDate applicationDate, LocalDate deadline, String status,
                        String jobLink, String notes) {
        this.applicationId = applicationId;
        this.companyName = companyName;
        this.jobTitle = jobTitle;
        this.applicationDate = applicationDate;
        this.deadline = deadline;
        this.status = status;
        this.jobLink = jobLink;
        this.notes = notes;
    }

    // Constructor for new applications (no ID yet)
    public Application(String companyName, String jobTitle, LocalDate applicationDate,
                        LocalDate deadline, String jobLink, String notes) {
        this(-1, companyName, jobTitle, applicationDate, deadline, "Applied", jobLink, notes);
    }

    public int getApplicationId() { return applicationId; }
    public String getCompanyName() { return companyName; }
    public String getJobTitle() { return jobTitle; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public LocalDate getDeadline() { return deadline; }
    public String getStatus() { return status; }
    public String getJobLink() { return jobLink; }
    public String getNotes() { return notes; }

    @Override
    public String toString() {
        return String.format("[%d] %s - %s | Applied: %s | Deadline: %s | Status: %s",
                applicationId, companyName, jobTitle,
                applicationDate, deadline == null ? "N/A" : deadline, status);
    }
}
