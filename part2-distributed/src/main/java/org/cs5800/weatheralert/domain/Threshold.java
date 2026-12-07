package org.cs5800.weatheralert.domain;

/**
 * Temperature threshold pair for a subscription.
 */
public final class Threshold {

    private final double minTempC;
    private final double maxTempC;

    public Threshold(double minTempC, double maxTempC) {
        if (minTempC > maxTempC) {
            throw new IllegalArgumentException("minTempC must be <= maxTempC");
        }
        this.minTempC = minTempC;
        this.maxTempC = maxTempC;
    }

    public double getMinTempC() {
        return minTempC;
    }

    public double getMaxTempC() {
        return maxTempC;
    }

    public boolean isBreached(double temperatureC) {
        return temperatureC < minTempC || temperatureC > maxTempC;
    }

    public AlertSeverity severityFor(double temperatureC) {
        if (!isBreached(temperatureC)) {
            return AlertSeverity.INFO;
        }
        double delta = Math.max(minTempC - temperatureC, temperatureC - maxTempC);
        if (delta >= 10.0) {
            return AlertSeverity.CRITICAL;
        }
        if (delta >= 3.0) {
            return AlertSeverity.WARNING;
        }
        return AlertSeverity.INFO;
    }

    @Override
    public String toString() {
        return "Threshold{min=" + minTempC + ", max=" + maxTempC + "}";
    }
}
