package doctor;

import patient.Patient;

public class Cardiologist extends Doctor {

    public Cardiologist(String id, String name, int age) {
        super(id, name, age, Specialty.CARDIOLOGY);
    }

    @Override
    public String getRole() {
        return "Cardiologist";
    }

    @Override
    public String getTreatmentMessage(Patient patient) {
        return getName() + " is running an ECG and stabilising " + patient.getName() + "'s heart.";
    }

    @Override
    public int getAverageTreatmentMinutes() {
        return 45;
    }
}
