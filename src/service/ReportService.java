package service;

import model.Appointment;
import model.Bill;
import model.Doctor;
import model.EmergencyCase;
import model.Patient;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class ReportService {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final EmergencyService emergencyService;
    private final BillingService billingService;

    public ReportService() {
        patientService = new PatientService();
        doctorService = new DoctorService();
        appointmentService = new AppointmentService();
        emergencyService = new EmergencyService();
        billingService = new BillingService();
    }

    public void exportAllReports() {
        Path reportsDirectory =
                Paths.get(System.getProperty("user.dir"), "reports");

        exportPatientReport(reportsDirectory.resolve("patients.csv").toString());
        exportDoctorReport(reportsDirectory.resolve("doctors.csv").toString());
        exportAppointmentReport(reportsDirectory.resolve("appointments.csv").toString());
        exportEmergencyReport(reportsDirectory.resolve("emergencies.csv").toString());
        exportBillingReport(reportsDirectory.resolve("billing.csv").toString());
    }

    // Patient Report
    public void exportPatientReport(String filePath) {

        List<Patient> patients = patientService.getAllPatients().stream()
                .filter(patient -> patient != null && patient.getPatientId() > 0)
                .sorted(Comparator.comparing(
                        Patient::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(java.util.stream.Collectors.toList());

        exportCSVReport(patients, this::patientToCSV, filePath,
                "patient_id,name,age,gender,contact,address");
    }

    // Doctor Report
    public void exportDoctorReport(String filePath) {

        List<Doctor> doctors = doctorService.getAllDoctors().stream()
                .filter(doctor -> doctor != null && doctor.getDoctorId() > 0)
                .sorted(Comparator.comparing(
                        Doctor::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(java.util.stream.Collectors.toList());

        exportCSVReport(doctors, this::doctorToCSV, filePath,
                "doctor_id,name,specialization,experience,contact,consultation_fee");
    }

    // Appointment Report
    public void exportAppointmentReport(String filePath) {

        List<Appointment> appointments =
                appointmentService.getAllAppointments().stream()
                .filter(appointment -> appointment != null)
                .sorted(Comparator.comparing(Appointment::getDate)
                        .thenComparing(Appointment::getTime))
                .collect(java.util.stream.Collectors.toList());

        exportCSVReport(appointments, this::appointmentToCSV, filePath,
                "appointment_id,patient_id,doctor_id,date,time,reason,status");
    }

    // Emergency Report
    public void exportEmergencyReport(String filePath) {

        List<EmergencyCase> cases = emergencyService.getAllCases().stream()
                .filter(emergencyCase -> emergencyCase != null)
                .sorted(Comparator.comparing(
                        EmergencyCase::getReportedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(java.util.stream.Collectors.toList());

        exportCSVReport(cases, this::emergencyToCSV, filePath,
                "case_id,patient_id,patient_name,contact,location,severity,description,status,reported_at");
    }

    // Billing Report
    public void exportBillingReport(String filePath) {

        List<Bill> bills = billingService.getAllBills().stream()
                .filter(bill -> bill != null && bill.getBillId() > 0)
                .sorted(Comparator.comparingInt(Bill::getBillId))
                .collect(java.util.stream.Collectors.toList());

        exportCSVReport(bills, this::billToCSV, filePath,
                "bill_id,patient_id,patient_name,doctor_id,doctor_name,consultation_fee,other_charges,total,amount_paid,balance,payment_method,payment_status,created_at");
    }

    // Generic CSV Export Method
    public <T> void exportCSVReport(
            List<T> records,
            Function<T, String> rowMapper,
            String filePath,
            String header) {

        if (records == null || rowMapper == null || filePath == null
                || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Report data and file path are required.");
        }

        Path path = Paths.get(filePath);

        try {
            Path parent = path.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path, StandardCharsets.UTF_8)) {

                writer.write(header == null ? "" : header);
                writer.newLine();

                records.stream()
                        .filter(record -> record != null)
                        .map(rowMapper)
                        .forEach(row -> {
                            try {
                                writer.write(row);
                                writer.newLine();
                            } catch (IOException e) {
                                throw new ReportWriteException(e);
                            }
                        });
            }

            System.out.println(
                    "CSV report exported successfully: " + path);

        } catch (ReportWriteException e) {
            throw new IllegalStateException(
                    "Unable to write CSV report.", e.getCause());

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to export CSV report: " + e.getMessage(), e);
        }
    }

    // Patient CSV Conversion
    private String patientToCSV(Patient patient) {

        return patient.getPatientId() + ","
                + quote(patient.getName()) + ","
                + patient.getAge() + ","
                + quote(patient.getGender()) + ","
                + quote(patient.getContact()) + ","
                + quote(patient.getAddress());
    }

    // Doctor CSV Conversion
    private String doctorToCSV(Doctor doctor) {

        return doctor.getDoctorId() + ","
                + quote(doctor.getName()) + ","
                + quote(doctor.getSpecialization()) + ","
                + doctor.getExperience() + ","
                + quote(doctor.getContact()) + ","
                + doctor.getConsultationFee();
    }

    // Appointment CSV Conversion
    private String appointmentToCSV(Appointment appointment) {

        return appointment.getAppointmentId() + ","
                + appointment.getPatientId() + ","
                + appointment.getDoctorId() + ","
                + quote(appointment.getDate()) + ","
                + quote(appointment.getTime()) + ","
                + quote(appointment.getReason()) + ","
                + quote(appointment.getStatus());
    }

    // Emergency CSV Conversion
    private String emergencyToCSV(EmergencyCase emergencyCase) {

        return emergencyCase.getCaseId() + ","
                + emergencyCase.getPatientId() + ","
                + quote(emergencyCase.getPatientName()) + ","
                + quote(emergencyCase.getContact()) + ","
                + quote(emergencyCase.getLocation()) + ","
                + quote(emergencyCase.getSeverity()) + ","
                + quote(emergencyCase.getDescription()) + ","
                + quote(emergencyCase.getStatus()) + ","
                + quote(String.valueOf(emergencyCase.getReportedAt()));
    }

    // Billing CSV Conversion
    private String billToCSV(Bill bill) {

        return bill.getBillId() + ","
                + bill.getPatientId() + ","
                + quote(bill.getPatientName()) + ","
                + bill.getDoctorId() + ","
                + quote(bill.getDoctorName()) + ","
                + bill.getConsultationFee() + ","
                + bill.getOtherCharges() + ","
                + bill.getTotal() + ","
                + bill.getAmountPaid() + ","
                + bill.getBalance() + ","
                + quote(bill.getPaymentMethod()) + ","
                + quote(bill.getPaymentStatus()) + ","
                + quote(String.valueOf(bill.getCreatedAt()));
    }

    // CSV Escaping
    private String quote(String value) {
        return CsvUtil.quote(value);
    }

    private static class ReportWriteException extends RuntimeException {

        ReportWriteException(IOException cause) {
            super(cause);
        }
    }
}