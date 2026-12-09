package hospital;

import exception.InvalidVitalsException;
import patient.Symptom;
import patient.Vitals;

import java.util.List;

public class DemoData {

    public static int loadPatients(EmergencyRoom er) throws InvalidVitalsException {
        er.admitPatient("Arjun", 22, new Vitals(78, 99, 118, 36.8, 2), List.of(Symptom.MINOR_CUT));
        er.admitPatient("Priya", 34, new Vitals(105, 96, 115, 39.6, 4), List.of(Symptom.HIGH_FEVER));
        er.admitPatient("Karan", 41, new Vitals(95, 98, 130, 37.0, 7), List.of(Symptom.FRACTURE));
        er.admitPatient("Meera", 29, new Vitals(82, 99, 120, 36.9, 4), List.of(Symptom.SPRAIN));
        er.admitPatient("Sneha", 19, new Vitals(76, 99, 110, 36.6, 1), List.of(Symptom.MINOR_CUT));
        return 5;
    }
}
