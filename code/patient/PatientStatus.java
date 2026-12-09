package patient;

public enum PatientStatus {
    WAITING("Waiting"),
    IN_TREATMENT("In treatment"),
    DISCHARGED("Discharged");

    private final String label;

    PatientStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
