package triage;

import patient.Patient;
import patient.Symptom;

public class SymptomOnlyTriage implements TriageStrategy {

    @Override
    public int calculateScore(Patient patient) {
        int score = 0;
        for (Symptom symptom : patient.getSymptoms()) {
            score += symptom.getWeight();
        }
        return score;
    }

    @Override
    public String getName() {
        return "Symptoms only";
    }
}
