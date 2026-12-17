package archive.essentials.render;

/** A bounded midtone lift. Keep the source map intact for custom packs and repeat uploads. */
public final class Brightness {
    private final int[] output = new int[256];
    private final int[] channel = new int[256];
    private int level = -1;
    public int[] apply(int[] source, int percent) {
        if (percent == 0) return source;
        if (level != percent) {
            level = percent;
            for (int c = 0; c < 256; ++c) {
                double x = c / 255.0;
                channel[c] = c + (int)Math.round(0.65 * percent * 0.01 * c * (1.0 - x));
            }
        }
        // Zero block light and zero sky light belong to BTW or the resource pack.
        output[0] = source[0];
        for (int i = 1; i < output.length; ++i) {
            int c = source[i];
            output[i] = (c & 0xff000000) | channel[(c >>> 16) & 255] << 16
                | channel[(c >>> 8) & 255] << 8 | channel[c & 255];
        }
        return output;
    }
}
