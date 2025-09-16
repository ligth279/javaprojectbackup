package com.scheduler;

import com.scheduler.dao.*;
import com.scheduler.model.*;
import com.scheduler.service.SchedulerService;
import com.scheduler.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            SchedulerService schedulerService = new SchedulerService(conn);
            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.println("=== Timetable Scheduler Menu ===");
                System.out.println("1. Create User");
                System.out.println("2. Add Sleep Record");
                System.out.println("3. Add Work Schedule");
                System.out.println("4. Create Event");
                System.out.println("5. Add Subject");
                System.out.println("6. Generate Schedule Report");
                System.out.println("7. View Available Time Slots");
                System.out.println("8. View Timetable for User");
                System.out.println("0. Exit");
                System.out.println("================================");
                System.out.print("Enter your choice: ");
                int choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 8:
                        System.out.print("User ID: ");
                        int userId = Integer.parseInt(scanner.nextLine().trim());
                        try {
                            Map<String, String[]> timetable = schedulerService.generateTimetable(userId);
                            schedulerService.printTimetable(timetable);
                        } catch (SQLException e) {
                            System.out.println("Error generating timetable: " + e.getMessage());
                        }
                        break;
                    case 0:
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Feature not implemented in this demo.");
                }
                System.out.println();
            }
        } catch (Exception e) {
            System.out.println("Database connection error: " + e.getMessage());
        }
    }
}
