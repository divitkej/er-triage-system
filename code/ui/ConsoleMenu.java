package ui;

import doctor.Doctor;
import exception.InvalidVitalsException;
import exception.NoDoctorAvailableException;
import exception.PatientNotFoundException;
import hospital.DemoData;
import hospital.EmergencyRoom;
import hospital.PatientFileManager;
import patient.Patient;
import patient.Symptom;
import patient.Vitals;
import triage.Severity;
import triage.SymptomOnlyTriage;
import triage.VitalsAndSymptomsTriage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {

    private static final String DATA_FILE = "patients.csv";

    private final EmergencyRoom er;
    private final Scanner scanner;
    private boolean demoDataLoaded;

    public ConsoleMenu(EmergencyRoom er) {
        this.er = er;
        this.scanner = new Scanner(System.in);
        this.demoDataLoaded = false;
    }

    public void run() {
        System.out.println("==============================================");
        System.out.println("   HOSPITAL EMERGENCY ROOM TRIAGE SYSTEM");
        System.out.println("==============================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1:
                    admitPatient();
                    break;
                case 2:
                    viewQueue();
                    break;
                case 3:
                    assignNextPatient();
                    break;
                case 4:
                    dischargePatient();
                    break;
                case 5:
                    viewDoctors();
                    break;
                case 6:
                    er.printEndOfDayReport();
                    break;
                case 7:
                    loadDemoData();
                    break;
                case 8:
                    changeTriageStrategy();
                    break;
                case 9:
                    saveToFile();
                    break;
                case 10:
                    loadFromFile();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option, please choose 0-10.");
            }
        }
        System.out.println("System closed. Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("---------------- MAIN MENU ----------------");
        System.out.println("1. Admit patient");
        System.out.println("2. View waiting queue");
        System.out.println("3. Assign next patient to a doctor");
        System.out.println("4. Discharge patient");
        System.out.println("5. Doctors status");
        System.out.println("6. End-of-day report");
        System.out.println("7. Load demo data");
        System.out.println("8. Change triage strategy");
        System.out.println("9. Save patients to file");
        System.out.println("10. Load patients from file");
        System.out.println("0. Exit");
    }

    private void admitPatient() {
        System.out.println();
        System.out.println("--- Admit new patient ---");
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        List<Symptom> symptoms = readSymptoms();

        System.out.println("Enter vitals:");
        int heartRate = readInt("  Heart rate (bpm): ");
        int oxygen = readInt("  Oxygen level (%): ");
        int systolicBP = readInt("  Systolic BP (mmHg): ");
        double temperature = readDouble("  Temperature (C): ");
        int pain = readInt("  Pain level (0-10): ");

        try {
            Vitals vitals = new Vitals(heartRate, oxygen, systolicBP, temperature, pain);
            Patient patient = er.admitPatient(name, age, vitals, symptoms);

            System.out.println();
            System.out.println("Admitted " + patient.getId() + " " + patient.getName());
            System.out.println("  Triage score : " + patient.getTriageScore() + " (" + er.getTriageStrategy().getName() + ")");
            System.out.println("  Severity     : " + patient.getSeverity() + " - " + patient.getSeverity().getLabel());
            System.out.println("  Needs        : " + patient.getRequiredSpecialty().getDisplayName());
            System.out.println("  Queue place  : " + er.getQueuePosition(patient) + " of " + er.getWaitingCount());
            if (patient.getSeverity() == Severity.CRITICAL) {
                System.out.println("  *** CRITICAL PATIENT - assign a doctor now (option 3) ***");
            }
        } catch (InvalidVitalsException e) {
            System.out.println();
            System.out.println("ERROR - Invalid vitals: " + e.getMessage());
            System.out.println("Patient was NOT admitted. Please re-check the readings.");
        } catch (IllegalArgumentException e) {
            System.out.println();
            System.out.println("ERROR - " + e.getMessage());
            System.out.println("Patient was NOT admitted.");
        }
    }

    private List<Symptom> readSymptoms() {
        Symptom[] all = Symptom.values();
        System.out.println("Symptoms:");
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i].getLabel());
        }

        while (true) {
            String line = readLine("Enter symptom numbers separated by commas (e.g. 1,6): ");
            String[] parts = line.split(",");
            List<Symptom> chosen = new ArrayList<>();
            boolean valid = true;

            for (String part : parts) {
                try {
                    int number = Integer.parseInt(part.trim());
                    if (number < 1 || number > all.length) {
                        valid = false;
                        break;
                    }
                    Symptom symptom = all[number - 1];
                    if (!chosen.contains(symptom)) {
                        chosen.add(symptom);
                    }
                } catch (NumberFormatException e) {
                    valid = false;
                    break;
                }
            }

            if (valid && !chosen.isEmpty()) {
                return chosen;
            }
            System.out.println("Please enter numbers between 1 and " + all.length + ", separated by commas.");
        }
    }

    private void viewQueue() {
        List<Patient> queue = er.getWaitingQueueInOrder();
        System.out.println();
        System.out.println("--- Waiting queue (most critical first, then earliest arrival) ---");
        if (queue.isEmpty()) {
            System.out.println("No patients waiting.");
            return;
        }
        System.out.printf("%-4s %-4s %-10s %-4s %-9s %-6s %-17s %s%n",
                "Pos", "ID", "Name", "Age", "Severity", "Score", "Needs", "Symptoms");
        int position = 1;
        for (Patient patient : queue) {
            System.out.printf("%-4d %-4s %-10s %-4d %-9s %-6d %-17s %s%n",
                    position, patient.getId(), patient.getName(), patient.getAge(), patient.getSeverity(),
                    patient.getTriageScore(), patient.getRequiredSpecialty().getDisplayName(),
                    patient.getSymptomsText());
            position++;
        }
    }

    private void assignNextPatient() {
        System.out.println();
        if (er.getWaitingCount() == 0) {
            System.out.println("No patients waiting.");
            return;
        }
        try {
            Patient patient = er.assignNextPatient();
            Doctor doctor = patient.getAssignedDoctor();
            System.out.println("Assigned " + patient.getId() + " " + patient.getName() + " (" + patient.getSeverity()
                    + ") to " + doctor.getName() + " [" + doctor.getRole() + "]");
            System.out.println("  " + doctor.getTreatmentMessage(patient));
            System.out.println("  Expected treatment time: about " + doctor.getAverageTreatmentMinutes() + " minutes");
        } catch (NoDoctorAvailableException e) {
            System.out.println("ERROR - " + e.getMessage());
        }
    }

    private void dischargePatient() {
        System.out.println();
        String id = readLine("Enter patient ID to discharge (e.g. P3): ");
        try {
            Patient patient = er.dischargePatient(id);
            System.out.println("Discharged " + patient.getId() + " " + patient.getName() + ". "
                    + patient.getAssignedDoctor().getName() + " is now available.");
        } catch (PatientNotFoundException e) {
            System.out.println("ERROR - " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("ERROR - " + e.getMessage());
        }
    }

    private void viewDoctors() {
        System.out.println();
        System.out.println("--- Doctors status ---");
        System.out.printf("%-3s %-10s %-18s %-17s %-8s %s%n", "ID", "Name", "Role", "Specialty", "Treated", "Status");
        for (Doctor doctor : er.getDoctors()) {
            String status;
            if (doctor.isAvailable()) {
                status = "Available";
            } else {
                Patient current = doctor.getCurrentPatient();
                status = "Treating " + current.getId() + " " + current.getName();
            }
            System.out.printf("%-3s %-10s %-18s %-17s %-8d %s%n", doctor.getId(), doctor.getName(), doctor.getRole(),
                    doctor.getSpecialty().getDisplayName(), doctor.getPatientsTreated(), status);
        }
    }

    private void loadDemoData() {
        System.out.println();
        if (demoDataLoaded) {
            System.out.println("Demo data is already loaded.");
            return;
        }
        try {
            int count = DemoData.loadPatients(er);
            demoDataLoaded = true;
            System.out.println("Loaded " + count + " demo patients into the waiting queue.");
        } catch (InvalidVitalsException e) {
            System.out.println("ERROR - Demo data has invalid vitals: " + e.getMessage());
        }
    }

    private void changeTriageStrategy() {
        System.out.println();
        System.out.println("Current strategy: " + er.getTriageStrategy().getName());
        System.out.println("1. Vitals + Symptoms (recommended)");
        System.out.println("2. Symptoms only");
        int choice = readInt("Choose strategy: ");
        if (choice == 1) {
            er.setTriageStrategy(new VitalsAndSymptomsTriage());
        } else if (choice == 2) {
            er.setTriageStrategy(new SymptomOnlyTriage());
        } else {
            System.out.println("Invalid choice, strategy not changed.");
            return;
        }
        System.out.println("Strategy changed to: " + er.getTriageStrategy().getName()
                + ". New admissions will be scored with it.");
    }

    private void saveToFile() {
        System.out.println();
        if (er.getTotalPatients() == 0) {
            System.out.println("ERROR - No patients to save yet.");
            return;
        }
        try {
            int count = PatientFileManager.save(er, DATA_FILE);
            System.out.println("Saved " + count + " patients to " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("ERROR - Could not save file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        System.out.println();
        if (er.getTotalPatients() > 0) {
            System.out.println("ERROR - Load only works on a fresh start (no patients admitted yet).");
            return;
        }
        try {
            int count = PatientFileManager.load(er, DATA_FILE);
            System.out.println("Loaded " + count + " patients from " + DATA_FILE + ". "
                    + er.getWaitingCount() + " are waiting in the queue.");
        } catch (IOException e) {
            System.out.println("ERROR - Could not load file: " + e.getMessage());
        } catch (InvalidVitalsException e) {
            System.out.println("ERROR - File contains invalid vitals: " + e.getMessage());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number (e.g. 37.5).");
            }
        }
    }
}
