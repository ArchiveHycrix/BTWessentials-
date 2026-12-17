package archive.essentials.audio;


/** Check local replacements that intentionally differ from the official SHA-1. */
final class Vorbis {
    private static final int[] CRC = new int[256];
    static {
        for (int i = 0; i < CRC.length; i++) {
            int v = i << 24;
            for (int j = 0; j < 8; j++) v = (v << 1) ^ (v < 0 ? 0x04c11db7 : 0);
            CRC[i] = v;
        }
    }

    static boolean valid(byte[] data) {
        if (data.length < 58 || data.length > 8_388_608) return false;
        int page = 0;
        boolean end = false;
        while (page < data.length) {
            if (page + 27 > data.length || data[page] != 'O' || data[page+1] != 'g' ||
                    data[page+2] != 'g' || data[page+3] != 'S' || data[page+4] != 0) return false;
            int payload = page + 27 + (data[page+26] & 255);
            if (payload > data.length) return false;
            int next = payload;
            for (int i = page+27; i < payload; i++) next += data[i] & 255;
            if (next > data.length) return false;
            if (page == 0 && (payload + 7 > next || data[payload] != 1 ||
                    !new String(data, payload+1, 6, java.nio.charset.StandardCharsets.US_ASCII).equals("vorbis"))) return false;
            int crc = 0;
            for (int i = page; i < next; i++) {
                int value = (i >= page+22 && i < page+26) ? 0 : data[i] & 255;
                crc = (crc << 8) ^ CRC[(crc >>> 24) ^ value];
            }
            for (int i = 0; i < 4; i++) {
                if ((byte)(crc >>> (i * 8)) != data[page+22+i]) return false;
            }
            end = (data[page+5] & 4) != 0;
            page = next;
        }
        return end;
    }
}
