package patient;

import doctor.Doctor;
import doctor.Specialty;
import person.Person;
import triage.Severity;

import java.util.ArrayList;
import java.util.List;

public class Patient extends Person implements Comparable<Patient> {

    private final int arrivalOrder;
    private final Vitals vitals;
    private final List<Symptom> symptoms;
    private int triageScore;
    private Severity severity;
    private PatientStatus status;
    private Doctor assignedDoctor;

    public Patient(int arrivalOrder, String name, int age, Vitals vitals, List<Symptom> symptoms) {
        super("P" + arrivalOrder, name, age);
        if (vitals == null) {
            throw new IllegalArgumentException("Vitals are required");
        }
        if (symptoms == null || symptoms.isEmpty()) {
            throw new IllegalArgumentException("At least one symptom is required");
        }
        this.arrivalOrder = arrivalOrder;
        this.vitals = vitals;
        this.symptoms = new ArrayList<>(symptoms);
        this.status = PatientStatus.WAITING;
    }

    public int getArrivalOrder() {
        return arrivalOrder;
    }

    public Vitals getVitals() {
        return vitals;
    }

    public List<Symptom> getSymptoms() {
        return new ArrayList<>(symptoms);
    }

    public int getTriageScore() {
        return triageScore;
    }

    public Severity getSeverity() {
        return severity;
    }

    public PatientStatus getStatus() {
        return status;
    }

    public Doctor getAssignedDoctor() {
        return assignedDoctor;
    }

    public String getSymptomsText() {
        String text = "";
        for (int i = 0; i < symptoms.size(); i++) {
            if (i > 0) {
                text = text + ", ";
            }
            text = text + symptoms.get(i).getLabel();
        }
        return text;
    }

    public Specialty getRequiredSpecialty() {
        Symptom mostSerious = symptoms.get(0);
        for (Symptom symptom : symptoms) {
            if (symptom.getWeight() > mostSerious.getWeight()) {
                mostSerious = symptom;
            }
        }
        return mostSerious.getSpecialty();
    }

    public void setTriageResult(int triageScore, Severity severity) {
        this.triageScore = triageScore;
        this.severity = severity;
    }

    public void startTreatment(Doctor doctor) {
        this.assignedDoctor = doctor;
        this.status = PatientStatus.IN_TREATMENT;
    }

    public void discharge() {
        this.status = PatientStatus.DISCHARGED;
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    @Override
    public int compareTo(Patient other) {
        int bySeverity = this.severity.compareTo(other.severity);
        if (bySeverity != 0) {
            return bySeverity;
        }
        return Integer.compare(this.arrivalOrder, other.arrivalOrder);
    }

    @Override
    public String toString() {
        return getId() + " | " + getName() + ", " + getAge() + " | " + severity + " (" + triageScore + ") | "
                + getSymptomsText() + " | " + status.getLabel();
    }
}
