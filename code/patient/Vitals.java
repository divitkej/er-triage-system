package patient;

import exception.InvalidVitalsException;

public class Vitals {

    public static final int MIN_HEART_RATE = 20;
    public static final int MAX_HEART_RATE = 250;
    public static final int MIN_OXYGEN = 50;
    public static final int MAX_OXYGEN = 100;
    public static final int MIN_SYSTOLIC_BP = 50;
    public static final int MAX_SYSTOLIC_BP = 250;
    public static final double MIN_TEMPERATURE = 30.0;
    public static final double MAX_TEMPERATURE = 45.0;
    public static final int MIN_PAIN = 0;
    public static final int MAX_PAIN = 10;

    private final int heartRate;
    private final int oxygenLevel;
    private final int systolicBP;
    private final double temperature;
    private final int painLevel;

    public Vitals(int heartRate, int oxygenLevel, int systolicBP, double temperature, int painLevel)
            throws InvalidVitalsException {
        if (heartRate < MIN_HEART_RATE || heartRate > MAX_HEART_RATE) {
            throw new InvalidVitalsException("Heart rate must be " + MIN_HEART_RATE + "-" + MAX_HEART_RATE
                    + " bpm, got " + heartRate);
        }
        if (oxygenLevel < MIN_OXYGEN || oxygenLevel > MAX_OXYGEN) {
            throw new InvalidVitalsException("Oxygen level must be " + MIN_OXYGEN + "-" + MAX_OXYGEN
                    + "%, got " + oxygenLevel + "%");
        }
        if (systolicBP < MIN_SYSTOLIC_BP || systolicBP > MAX_SYSTOLIC_BP) {
            throw new InvalidVitalsException("Systolic BP must be " + MIN_SYSTOLIC_BP + "-" + MAX_SYSTOLIC_BP
                    + " mmHg, got " + systolicBP);
        }
        if (Double.isNaN(temperature) || temperature < MIN_TEMPERATURE || temperature > MAX_TEMPERATURE) {
            throw new InvalidVitalsException("Temperature must be " + MIN_TEMPERATURE + "-" + MAX_TEMPERATURE
                    + " C, got " + temperature);
        }
        if (painLevel < MIN_PAIN || painLevel > MAX_PAIN) {
            throw new InvalidVitalsException("Pain level must be " + MIN_PAIN + "-" + MAX_PAIN + ", got " + painLevel);
        }
        this.heartRate = heartRate;
        this.oxygenLevel = oxygenLevel;
        this.systolicBP = systolicBP;
        this.temperature = temperature;
        this.painLevel = painLevel;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public int getOxygenLevel() {
        return oxygenLevel;
    }

    public int getSystolicBP() {
        return systolicBP;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getPainLevel() {
        return painLevel;
    }

    @Override
    public String toString() {
        return "HR " + heartRate + ", O2 " + oxygenLevel + "%, BP " + systolicBP
                + ", Temp " + temperature + ", Pain " + painLevel;
    }
}
