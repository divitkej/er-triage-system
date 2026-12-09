package triage;

import patient.Patient;

public interface TriageStrategy {

    int calculateScore(Patient patient);

    String getName();
}
