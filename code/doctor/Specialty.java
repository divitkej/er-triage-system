package doctor;

public enum Specialty {
    CARDIOLOGY("Cardiology"),
    ORTHOPEDICS("Orthopedics"),
    NEUROLOGY("Neurology"),
    GENERAL("General Medicine");

    private final String displayName;

    Specialty(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
