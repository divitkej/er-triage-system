package triage;

import patient.Patient;
import patient.Symptom;
import patient.Vitals;

public class VitalsAndSymptomsTriage implements TriageStrategy {

    @Override
    public int calculateScore(Patient patient) {
        int score = 0;

        for (Symptom symptom : patient.getSymptoms()) {
            score += symptom.getWeight();
        }

        Vitals vitals = patient.getVitals();

        if (vitals.getOxygenLevel() < 90) {
            score += 30;
        } else if (vitals.getOxygenLevel() < 94) {
            score += 15;
        }

        if (vitals.getHeartRate() > 120 || vitals.getHeartRate() < 50) {
            score += 20;
        } else if (vitals.getHeartRate() > 100) {
            score += 10;
        }

        if (vitals.getSystolicBP() < 90) {
            score += 25;
        } else if (vitals.getSystolicBP() > 180) {
            score += 15;
        }

        if (vitals.getTemperature() >= 39.5 || vitals.getTemperature() < 35.0) {
            score += 10;
        }

        if (vitals.getPainLevel() >= 8) {
            score += 10;
        } else if (vitals.getPainLevel() >= 5) {
            score += 5;
        }

        return score;
    }

    @Override
    public String getName() {
        return "Vitals + Symptoms";
    }
}
