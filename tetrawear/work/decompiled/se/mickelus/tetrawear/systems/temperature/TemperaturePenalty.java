/*
 * Decompiled with CFR 0.152.
 */
package se.mickelus.tetrawear.systems.temperature;

public enum TemperaturePenalty {
    cool(true, false),
    cold(true, false),
    freezing(true, true),
    warm(false, false),
    hot(false, false),
    searing(false, true);

    private final boolean isCold;
    private final boolean isSevere;

    private TemperaturePenalty(boolean isCold, boolean isSevere) {
        this.isCold = isCold;
        this.isSevere = isSevere;
    }

    public boolean isCold() {
        return this.isCold;
    }

    public boolean isSevere() {
        return this.isSevere;
    }

    public static TemperaturePenalty get(int zone, int heatResistance, int coldResistance) {
        if (zone < 0) {
            int adjustedZone = (int)Math.ceil((float)(-zone - coldResistance) / 2.0f);
            if (adjustedZone == 1) {
                return cold;
            }
            if (adjustedZone > 1) {
                return freezing;
            }
        } else if (zone > 0) {
            int adjustedZone = (int)Math.ceil((float)(zone - heatResistance) / 2.0f);
            if (adjustedZone == 1) {
                return hot;
            }
            if (adjustedZone > 1) {
                return searing;
            }
        }
        return null;
    }
}

