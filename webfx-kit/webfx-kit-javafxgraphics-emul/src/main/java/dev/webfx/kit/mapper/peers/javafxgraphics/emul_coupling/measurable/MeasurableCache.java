package dev.webfx.kit.mapper.peers.javafxgraphics.emul_coupling.measurable;

import javafx.geometry.Bounds;

/**
 * Cache of the sizes measured by a peer (ex: through the browser DOM, which is expensive as it forces a synchronous
 * layout). For each dimension, it memorizes the size measured with no constraint on the other dimension (negative
 * value), and the sizes measured for the last few positive values of the other dimension (layouts such as GridPane
 * often ask the same node for its height with several widths during the same pass).
 *
 * @author Bruno Salmon
 */
public final class MeasurableCache {

    // Number of positive values memorized per dimension (the oldest one is replaced when full)
    private static final int POSITIVE_ENTRIES = 4;

    private Bounds cachedLayoutBounds;

    private double negWidthSize = -1;
    private final double[] posWidthValues = new double[POSITIVE_ENTRIES];
    private final double[] posWidthSizes = new double[POSITIVE_ENTRIES];
    private int posWidthCount, posWidthNext;

    private double negHeightSize = -1;
    private final double[] posHeightValues = new double[POSITIVE_ENTRIES];
    private final double[] posHeightSizes = new double[POSITIVE_ENTRIES];
    private int posHeightCount, posHeightNext;

    public Bounds getCachedLayoutBounds() {
        return cachedLayoutBounds;
    }

    public void setCachedLayoutBounds(Bounds cachedLayoutBounds) {
        this.cachedLayoutBounds = cachedLayoutBounds;
    }

    public double getCachedSize(double value, boolean width) {
        if (value < 0)
            return width ? negWidthSize : negHeightSize;
        double[] values = width ? posWidthValues : posHeightValues;
        int count = width ? posWidthCount : posHeightCount;
        for (int i = 0; i < count; i++) {
            if (values[i] == value)
                return (width ? posWidthSizes : posHeightSizes)[i];
        }
        return -1;
    }

    public void setCachedSize(double value, boolean width, double size) {
        if (value < 0) {
            if (width)
                negWidthSize = size;
            else
                negHeightSize = size;
            return;
        }
        double[] values = width ? posWidthValues : posHeightValues;
        double[] sizes = width ? posWidthSizes : posHeightSizes;
        int count = width ? posWidthCount : posHeightCount;
        for (int i = 0; i < count; i++) {
            if (values[i] == value) { // Already memorized => just updating the size
                sizes[i] = size;
                return;
            }
        }
        int index;
        if (count < POSITIVE_ENTRIES) {
            index = count;
            if (width)
                posWidthCount++;
            else
                posHeightCount++;
        } else { // Full => replacing the oldest entry
            index = width ? posWidthNext : posHeightNext;
            if (width)
                posWidthNext = (posWidthNext + 1) % POSITIVE_ENTRIES;
            else
                posHeightNext = (posHeightNext + 1) % POSITIVE_ENTRIES;
        }
        values[index] = value;
        sizes[index] = size;
    }

    public void clearCache() {
        negWidthSize = negHeightSize = -1;
        posWidthCount = posWidthNext = posHeightCount = posHeightNext = 0;
        cachedLayoutBounds = null;
    }
}
