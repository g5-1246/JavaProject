package cli;

import java.util.Scanner;

import service.PatientService;
import service.DoctorService;
import service.AppointmentService;
import service.EmergencyService;
import service.BillingService;
import service.EmergencyQueue;

public class CareX24CLI {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Initialize Services
        PatientService patientService = new PatientService();
        DoctorService doctorService = new DoctorService();
        AppointmentService appointmentService =
                new AppointmentService();

        EmergencyService emergencyService =
                new EmergencyService();

        BillingService billingService =
                new BillingService();

        // Initialize Emergency Queue
        EmergencyQueue emergencyQueue =
                new EmergencyQueue();

        // Start Consumer Thread
        emergencyQueue.startConsumer();

        // Initialize Menus
        PatientMenu patientMenu =
                new PatientMenu(sc, patientService);

        DoctorMenu doctorMenu =
                new DoctorMenu(sc, doctorService);

        AppointmentMenu appointmentMenu =
                new AppointmentMenu(
                        sc,
                        appointmentService,
                        patientService,
                        doctorService
                );

        // Initialize Emergency Menu with Queue
        EmergencyMenu emergencyMenu =
                new EmergencyMenu(
                        sc,
                        emergencyService,
                        patientService,
                        emergencyQueue
                );

        BillingMenu billingMenu =
                new BillingMenu(
                        sc,
                        billingService,
                        patientService,
                        doctorService
                );

        int choice = 0;

        try {

            do {

                System.out.println("\n======================================");
                System.out.println("              CAREX24");
                System.out.println("     HEALTHCARE MANAGEMENT SYSTEM");
                System.out.println("======================================");

                System.out.println("1. Patient Management");
                System.out.println("2. Doctor Management");
                System.out.println("3. Appointment Management");
                System.out.println("4. Emergency Management");
                System.out.println("5. Billing Management");
                System.out.println("6. Exit");

                System.out.print("\nEnter your choice: ");

                while (!sc.hasNextInt()) {
                    System.out.print(
                            "Please enter a valid number: "
                    );
                    sc.next();
                }

                choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        patientMenu.showMenu();
                        break;

                    case 2:
                        doctorMenu.showMenu();
                        break;

                    case 3:
                        appointmentMenu.showMenu();
                        break;

                    case 4:
                        emergencyMenu.showMenu();
                        break;

                    case 5:
                        billingMenu.showMenu();
                        break;

                    case 6:
                        System.out.println(
                                "\nThank you for using CareX24!"
                        );
                        break;

                    default:
                        System.out.println(
                                "Invalid choice! Try again."
                        );
                }

            } while (choice != 6);

        } finally {

            // Stop Consumer Thread
            emergencyQueue.shutdown();

            // Close Scanner
            sc.close();
        }
    }
}