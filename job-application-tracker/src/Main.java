import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ApplicationDAO dao = new ApplicationDAO();
        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== Job Application Tracker =====");
            System.out.println("1. Add Application");
            System.out.println("2. View All Applications");
            System.out.println("3. View Applications by Status");
            System.out.println("4. View Upcoming Deadlines (next 7 days)");
            System.out.println("5. Update Application Status");
            System.out.println("6. Delete Application");
            System.out.println("7. View Status Summary (Dashboard)");
            System.out.println("8. Exit");
            System.out.print("Enter choice: ");
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> {
                    System.out.print("Company name: ");
                    String company = scanner.nextLine();
                    System.out.print("Job title: ");
                    String title = scanner.nextLine();
                    System.out.print("Application date (YYYY-MM-DD): ");
                    LocalDate appDate = LocalDate.parse(scanner.nextLine());
                    System.out.print("Deadline (YYYY-MM-DD, leave blank if none): ");
                    String deadlineInput = scanner.nextLine();
                    LocalDate deadline = deadlineInput.isBlank() ? null : LocalDate.parse(deadlineInput);
                    System.out.print("Job link: ");
                    String link = scanner.nextLine();
                    System.out.print("Notes: ");
                    String notes = scanner.nextLine();

                    dao.addApplication(new Application(company, title, appDate, deadline, link, notes));
                }
                case 2 -> {
                    List<Application> apps = dao.getAllApplications();
                    apps.forEach(System.out::println);
                }
                case 3 -> {
                    System.out.print("Enter status (Applied/Assessment/Interview/Offer/Rejected/Withdrawn): ");
                    String status = scanner.nextLine();
                    List<Application> apps = dao.getApplicationsByStatus(status);
                    apps.forEach(System.out::println);
                }
                case 4 -> {
                    List<Application> apps = dao.getUpcomingDeadlines(7);
                    if (apps.isEmpty()) {
                        System.out.println("No upcoming deadlines in the next 7 days.");
                    } else {
                        apps.forEach(System.out::println);
                    }
                }
                case 5 -> {
                    System.out.print("Application ID: ");
                    int id = Integer.parseInt(scanner.nextLine());
                    System.out.print("New status: ");
                    String newStatus = scanner.nextLine();
                    dao.updateStatus(id, newStatus);
                }
                case 6 -> {
                    System.out.print("Application ID to delete: ");
                    int id = Integer.parseInt(scanner.nextLine());
                    dao.deleteApplication(id);
                }
                case 7 -> {
                    Map<String, Integer> summary = dao.getStatusSummary();
                    System.out.println("--- Application Status Summary ---");
                    summary.forEach((status, count) -> System.out.println(status + ": " + count));
                }
                case 8 -> System.out.println("Exiting. Good luck with your applications!");
                default -> System.out.println("Invalid choice, try again.");
            }
        } while (choice != 8);

        scanner.close();
    }
}
