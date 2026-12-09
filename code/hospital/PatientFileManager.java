package hospital;

import doctor.Doctor;
import exception.InvalidVitalsException;
import patient.Patient;
import patient.PatientStatus;
import patient.Symptom;
import patient.Vitals;
import triage.Severity;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PatientFileManager {

    private static final String HEADER =
            "arrival,name,age,symptoms,heartRate,oxygen,systolicBP,temperature,pain,score,severity,status,doctorId";
    private static final int COLUMNS = 13;

    public static int save(EmergencyRoom er, String fileName) throws IOException {
        List<Patient> patients = er.getAllPatients();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(HEADER);
            writer.newLine();
            for (Patient patient : patients) {
                writer.write(toCsvLine(patient));
                writer.newLine();
            }
        }
        return patients.size();
    }

    private static String toCsvLine(Patient patient) {
        Vitals vitals = patient.getVitals();

        String symptomsText = "";
        List<Symptom> symptoms = patient.getSymptoms();
        for (int i = 0; i < symptoms.size(); i++) {
            if (i > 0) {
                symptomsText = symptomsText + ";";
            }
            symptomsText = symptomsText + symptoms.get(i).name();
        }

        String doctorId = "-";
        if (patient.getAssignedDoctor() != null) {
            doctorId = patient.getAssignedDoctor().getId();
        }

        return patient.getArrivalOrder() + "," + patient.getName().replace(",", ";") + "," + patient.getAge() + ","
                + symptomsText + "," + vitals.getHeartRate() + "," + vitals.getOxygenLevel() + ","
                + vitals.getSystolicBP() + "," + vitals.getTemperature() + "," + vitals.getPainLevel() + ","
                + patient.getTriageScore() + "," + patient.getSeverity().name() + ","
                + patient.getStatus().name() + "," + doctorId;
    }

    public static int load(EmergencyRoom er, String fileName) throws IOException, InvalidVitalsException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            reader.readLine();
            String line = reader.readLine();
            while (line != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
                line = reader.readLine();
            }
        }

        List<Patient> patients = new ArrayList<>();
        List<PatientStatus> statuses = new ArrayList<>();
        List<Doctor> doctors = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 2;
            String[] parts = lines.get(i).split(",");
            if (parts.length != COLUMNS) {
                throw new IOException("Line " + lineNumber + " should have " + COLUMNS + " values, found " + parts.length);
            }

            try {
                int arrival = Integer.parseInt(parts[0]);
                String name = parts[1];
                int age = Integer.parseInt(parts[2]);

                List<Symptom> symptoms = new ArrayList<>();
                for (String symptomName : parts[3].split(";")) {
                    symptoms.add(Symptom.valueOf(symptomName));
                }

                Vitals vitals = new Vitals(Integer.parseInt(parts[4]), Integer.parseInt(parts[5]),
                        Integer.parseInt(parts[6]), Double.parseDouble(parts[7]), Integer.parseInt(parts[8]));

                Patient patient = new Patient(arrival, name, age, vitals, symptoms);
                patient.setTriageResult(Integer.parseInt(parts[9]), Severity.valueOf(parts[10]));

                PatientStatus status = PatientStatus.valueOf(parts[11]);
                Doctor doctor = null;
                if (status != PatientStatus.WAITING) {
                    doctor = er.findDoctorById(parts[12]);
                    if (doctor == null) {
                        throw new IOException("Line " + lineNumber + " refers to unknown doctor " + parts[12]);
                    }
                }

                patients.add(patient);
                statuses.add(status);
                doctors.add(doctor);
            } catch (InvalidVitalsException e) {
                throw new InvalidVitalsException("Line " + lineNumber + ": " + e.getMessage());
            } catch (IllegalArgumentException e) {
                throw new IOException("Line " + lineNumber + " has invalid data (" + e.getMessage() + ")");
            }
        }

        for (int i = 0; i < patients.size(); i++) {
            er.restorePatient(patients.get(i), statuses.get(i), doctors.get(i));
        }
        return patients.size();
    }
}
