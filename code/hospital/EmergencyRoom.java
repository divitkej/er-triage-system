package hospital;

import doctor.Doctor;
import doctor.Specialty;
import exception.NoDoctorAvailableException;
import exception.PatientNotFoundException;
import patient.Patient;
import patient.PatientStatus;
import patient.Symptom;
import patient.Vitals;
import triage.Severity;
import triage.TriageStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class EmergencyRoom {

    private final PriorityQueue<Patient> waitingQueue;
    private final List<Doctor> doctors;
    private final List<Patient> allPatients;
    private TriageStrategy triageStrategy;
    private int nextArrivalNumber;

    public EmergencyRoom(TriageStrategy triageStrategy) {
        this.waitingQueue = new PriorityQueue<>();
        this.doctors = new ArrayList<>();
        this.allPatients = new ArrayList<>();
        this.triageStrategy = triageStrategy;
        this.nextArrivalNumber = 1;
    }

    public void addDoctor(Doctor doctor) {
        doctors.add(doctor);
    }

    public List<Doctor> getDoctors() {
        return new ArrayList<>(doctors);
    }

    public TriageStrategy getTriageStrategy() {
        return triageStrategy;
    }

    public void setTriageStrategy(TriageStrategy triageStrategy) {
        this.triageStrategy = triageStrategy;
    }

    public int getWaitingCount() {
        return waitingQueue.size();
    }

    public int getTotalPatients() {
        return allPatients.size();
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(allPatients);
    }

    public Doctor findDoctorById(String id) {
        for (Doctor doctor : doctors) {
            if (doctor.getId().equalsIgnoreCase(id)) {
                return doctor;
            }
        }
        return null;
    }

    public void restorePatient(Patient patient, PatientStatus status, Doctor doctor) {
        if (status == PatientStatus.WAITING) {
            waitingQueue.add(patient);
        } else if (status == PatientStatus.IN_TREATMENT) {
            patient.startTreatment(doctor);
            doctor.startTreatment(patient);
        } else {
            patient.startTreatment(doctor);
            patient.discharge();
            doctor.recordCompletedTreatment();
        }
        allPatients.add(patient);
        if (patient.getArrivalOrder() >= nextArrivalNumber) {
            nextArrivalNumber = patient.getArrivalOrder() + 1;
        }
    }

    public Patient admitPatient(String name, int age, Vitals vitals, List<Symptom> symptoms) {
        Patient patient = new Patient(nextArrivalNumber, name, age, vitals, symptoms);
        nextArrivalNumber++;

        int score = triageStrategy.calculateScore(patient);
        patient.setTriageResult(score, Severity.fromScore(score));

        waitingQueue.add(patient);
        allPatients.add(patient);
        return patient;
    }

    public Patient createTriagePreview(Vitals vitals, List<Symptom> symptoms) {
        Patient preview = new Patient(0, "Preview", 0, vitals, symptoms);
        int score = triageStrategy.calculateScore(preview);
        preview.setTriageResult(score, Severity.fromScore(score));
        return preview;
    }

    public List<Patient> getWaitingQueueInOrder() {
        PriorityQueue<Patient> copy = new PriorityQueue<>(waitingQueue);
        List<Patient> ordered = new ArrayList<>();
        while (!copy.isEmpty()) {
            ordered.add(copy.poll());
        }
        return ordered;
    }

    public int getQueuePosition(Patient patient) {
        return getWaitingQueueInOrder().indexOf(patient) + 1;
    }

    public Patient assignNextPatient() throws NoDoctorAvailableException {
        Patient next = waitingQueue.peek();
        if (next == null) {
            return null;
        }

        Specialty needed = next.getRequiredSpecialty();
        Doctor doctor = findAvailableDoctor(needed);
        if (doctor == null) {
            throw new NoDoctorAvailableException("No doctor available for " + next.getId() + " " + next.getName()
                    + " (needs " + needed.getDisplayName() + "). Patient stays at the top of the queue.");
        }

        waitingQueue.poll();
        doctor.startTreatment(next);
        next.startTreatment(doctor);
        return next;
    }

    private Doctor findAvailableDoctor(Specialty needed) {
        for (Doctor doctor : doctors) {
            if (doctor.isAvailable() && doctor.getSpecialty() == needed) {
                return doctor;
            }
        }
        for (Doctor doctor : doctors) {
            if (doctor.isAvailable() && doctor.canTreat(needed)) {
                return doctor;
            }
        }
        return null;
    }

    public Patient findPatient(String id) throws PatientNotFoundException {
        for (Patient patient : allPatients) {
            if (patient.getId().equalsIgnoreCase(id)) {
                return patient;
            }
        }
        throw new PatientNotFoundException("No patient found with ID " + id);
    }

    public Patient dischargePatient(String id) throws PatientNotFoundException {
        Patient patient = findPatient(id);
        if (patient.getStatus() != PatientStatus.IN_TREATMENT) {
            throw new IllegalStateException(patient.getId() + " " + patient.getName()
                    + " cannot be discharged (status: " + patient.getStatus().getLabel() + ")");
        }
        patient.getAssignedDoctor().finishTreatment();
        patient.discharge();
        return patient;
    }

    public void printEndOfDayReport() {
        System.out.println();
        System.out.print(buildEndOfDayReport());
    }

    public String buildEndOfDayReport() {
        int waiting = 0;
        int inTreatment = 0;
        int discharged = 0;
        for (Patient patient : allPatients) {
            if (patient.getStatus() == PatientStatus.WAITING) {
                waiting++;
            } else if (patient.getStatus() == PatientStatus.IN_TREATMENT) {
                inTreatment++;
            } else {
                discharged++;
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("=============== END OF DAY REPORT ===============\n");
        report.append("Triage strategy in use : ").append(triageStrategy.getName()).append("\n");
        report.append("Total patients admitted: ").append(allPatients.size()).append("\n");
        report.append("  Waiting: ").append(waiting).append("  |  In treatment: ").append(inTreatment)
                .append("  |  Discharged: ").append(discharged).append("\n");

        report.append("\nPatients by severity:\n");
        for (Severity severity : Severity.values()) {
            int count = 0;
            for (Patient patient : allPatients) {
                if (patient.getSeverity() == severity) {
                    count++;
                }
            }
            report.append(String.format("  %-9s %d\n", severity, count));
        }

        report.append("\nDoctor workload:\n");
        for (Doctor doctor : doctors) {
            String current;
            if (doctor.isAvailable()) {
                current = "available";
            } else {
                current = "treating " + doctor.getCurrentPatient().getId();
            }
            report.append(String.format("  %-3s %-10s %-18s treated: %d  (%s)\n", doctor.getId(), doctor.getName(),
                    doctor.getRole(), doctor.getPatientsTreated(), current));
        }

        report.append("\nDischarged patients:\n");
        if (discharged == 0) {
            report.append("  none\n");
        }
        for (Patient patient : allPatients) {
            if (patient.getStatus() == PatientStatus.DISCHARGED) {
                report.append("  ").append(patient.getId()).append(" ").append(patient.getName()).append(" - ")
                        .append(patient.getSeverity()).append(" - treated by ")
                        .append(patient.getAssignedDoctor().getName()).append("\n");
            }
        }

        report.append("\nStill waiting (highest priority first):\n");
        List<Patient> stillWaiting = getWaitingQueueInOrder();
        if (stillWaiting.isEmpty()) {
            report.append("  none\n");
        }
        for (Patient patient : stillWaiting) {
            report.append("  ").append(patient.getId()).append(" ").append(patient.getName()).append(" - ")
                    .append(patient.getSeverity()).append("\n");
        }
        report.append("=================================================\n");
        return report.toString();
    }
}
