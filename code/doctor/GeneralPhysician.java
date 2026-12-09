package doctor;

import patient.Patient;

public class GeneralPhysician extends Doctor {

    public GeneralPhysician(String id, String name, int age) {
        super(id, name, age, Specialty.GENERAL);
    }

    @Override
    public String getRole() {
        return "General Physician";
    }

    @Override
    public boolean canTreat(Specialty needed) {
        return true;
    }

    @Override
    public String getTreatmentMessage(Patient patient) {
        return getName() + " is examining " + patient.getName() + " and starting treatment.";
    }

    @Override
    public int getAverageTreatmentMinutes() {
        return 20;
    }
}
