package triage;

public enum Severity {
    CRITICAL(70, "Immediate - life threatening"),
    URGENT(45, "See within 15 minutes"),
    MODERATE(25, "See within 1 hour"),
    MINOR(0, "See within 2 hours");

    private final int minScore;
    private final String label;

    Severity(int minScore, String label) {
        this.minScore = minScore;
        this.label = label;
    }

    public int getMinScore() {
        return minScore;
    }

    public String getLabel() {
        return label;
    }

    public static Severity fromScore(int score) {
        for (Severity severity : values()) {
            if (score >= severity.minScore) {
                return severity;
            }
        }
        return MINOR;
    }
}
