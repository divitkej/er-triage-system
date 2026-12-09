package doctor;

import patient.Patient;
import person.Person;

public abstract class Doctor extends Person {

    private final Specialty specialty;
    private Patient currentPatient;
    private int patientsTreated;

    public Doctor(String id, String name, int age, Specialty specialty) {
        super(id, name, age);
        this.specialty = specialty;
        this.currentPatient = null;
        this.patientsTreated = 0;
    }

    public Specialty getSpecialty() {
        return specialty;
    }

    public Patient getCurrentPatient() {
        return currentPatient;
    }

    public int getPatientsTreated() {
        return patientsTreated;
    }

    public boolean isAvailable() {
        return currentPatient == null;
    }

    public boolean canTreat(Specialty needed) {
        return specialty == needed;
    }

    public void startTreatment(Patient patient) {
        this.currentPatient = patient;
    }

    public void finishTreatment() {
        this.currentPatient = null;
        recordCompletedTreatment();
    }

    public void recordCompletedTreatment() {
        this.patientsTreated++;
    }

    public abstract String getTreatmentMessage(Patient patient);

    public abstract int getAverageTreatmentMinutes();
}
