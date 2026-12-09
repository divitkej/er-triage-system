package doctor;

import patient.Patient;

public class Neurologist extends Doctor {

    public Neurologist(String id, String name, int age) {
        super(id, name, age, Specialty.NEUROLOGY);
    }

    @Override
    public String getRole() {
        return "Neurologist";
    }

    @Override
    public String getTreatmentMessage(Patient patient) {
        return getName() + " is ordering a CT scan and doing neuro checks on " + patient.getName() + ".";
    }

    @Override
    public int getAverageTreatmentMinutes() {
        return 50;
    }
}
