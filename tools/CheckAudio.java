import java.nio.file.*;
import java.net.*;
import paulscode.sound.*;
import paulscode.sound.codecs.CodecJOrbis;

/** Optional test using a game's existing codec JARs, full cache and CE release. */
class CheckAudio {
    private static long totalBytes;
    private static int count;

    private static void decode(URL u) {
        CodecJOrbis codec = new CodecJOrbis();
        try {
            if (!codec.initialize(u)) throw new IllegalArgumentException("Open failed: " + u);
            SoundBuffer pcm = codec.readAll();
            if (pcm == null || pcm.audioData == null || pcm.audioData.length < 2 ||
                    pcm.audioFormat == null || pcm.audioFormat.getSampleRate() <= 0)
                throw new IllegalStateException("Invalid PCM: " + u);
            boolean heard = false;
            for (byte b : pcm.audioData) if (b != 0) { heard = true; break; }
            if (!heard) throw new IllegalStateException("Silent PCM: " + u);
            count++;
            totalBytes += pcm.audioData.length;
            pcm.cleanup();
        } finally {
            codec.cleanup();
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Expected cache sound directory and BTW release JAR");
        SoundSystemConfig.setLogger(new SoundSystemLogger());
        Path data = Path.of("src/main/resources/archive_essentials");
        for (String line : Files.readAllLines(data.resolve("legacy.tsv")))
            decode(Path.of(args[0]).resolve(line.split("\\t")[0]).toUri().toURL());
        System.out.println("Decoded legacy files: " + count);
        String jar = "jar:" + Path.of(args[1]).toUri().toURL() + "!/assets/btw/sound/";
        for (String line : Files.readAllLines(data.resolve("native.txt")))
            decode(URI.create(jar + line.substring(4)).toURL());
        System.out.println("Decoded files including BTW: " + count + ", PCM bytes: " + totalBytes);
    }
}
