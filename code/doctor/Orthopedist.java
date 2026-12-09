package doctor;

import patient.Patient;

public class Orthopedist extends Doctor {

    public Orthopedist(String id, String name, int age) {
        super(id, name, age, Specialty.ORTHOPEDICS);
    }

    @Override
    public String getRole() {
        return "Orthopedist";
    }

    @Override
    public String getTreatmentMessage(Patient patient) {
        return getName() + " is ordering an X-ray and splinting " + patient.getName() + "'s injury.";
    }

    @Override
    public int getAverageTreatmentMinutes() {
        return 40;
    }
}
