package patient;

import doctor.Specialty;

public enum Symptom {
    CHEST_PAIN("Chest pain", 40, Specialty.CARDIOLOGY),
    BREATHING_DIFFICULTY("Breathing difficulty", 35, Specialty.GENERAL),
    HEAD_INJURY("Head injury", 35, Specialty.NEUROLOGY),
    SEIZURE("Seizure", 35, Specialty.NEUROLOGY),
    FRACTURE("Fracture", 20, Specialty.ORTHOPEDICS),
    HIGH_FEVER("High fever", 15, Specialty.GENERAL),
    SPRAIN("Sprain", 8, Specialty.ORTHOPEDICS),
    MINOR_CUT("Minor cut", 5, Specialty.GENERAL);

    private final String label;
    private final int weight;
    private final Specialty specialty;

    Symptom(String label, int weight, Specialty specialty) {
        this.label = label;
        this.weight = weight;
        this.specialty = specialty;
    }

    public String getLabel() {
        return label;
    }

    public int getWeight() {
        return weight;
    }

    public Specialty getSpecialty() {
        return specialty;
    }
}
