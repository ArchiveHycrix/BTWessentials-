package archive.essentials.audio;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;

public record SoundAsset(String name, String hash, int size) {
    public static final String INDEX = "legacy / 770572e819335b6c0a053f8378ad88eda189fc14";
    public SoundAsset {
        if (!name.matches("(?:[a-z0-9_]+/)+[a-z0-9_]+[.]ogg") || !hash.matches("[0-9a-f]{40}")
                || size < 32 || size > 2_000_000) throw new IllegalArgumentException("Invalid sound descriptor: " + name);
    }

    public static List<SoundAsset> catalog() throws IOException {
        List<SoundAsset> assets = new ArrayList<>();
        Set<String> paths = new HashSet<>();
        for (String row : lines("legacy.tsv")) {
            String[] fields = row.split("\t");
            if (fields.length != 3 || !paths.add(fields[0])) throw new IOException("Invalid catalog row: " + row);
            assets.add(new SoundAsset(fields[0], fields[1], Integer.parseInt(fields[2])));
        }
        if (assets.isEmpty()) throw new IOException("Empty sound catalog");
        return List.copyOf(assets);
    }

    static List<String> lines(String name) throws IOException {
        InputStream input = SoundAsset.class.getResourceAsStream("/archive_essentials/" + name);
        if (input == null) throw new FileNotFoundException(name);
        try (var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        }
    }

    public boolean matches(byte[] bytes) {
        if (bytes.length != size) return false;
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(bytes)).equals(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public boolean valid(Path path) throws IOException {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || Files.size(path) != size) return false;
        try (InputStream input = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)) {
            return matches(input.readNBytes(size + 1));
        }
    }

    public Path cached(Path game) throws IOException {
        Path root = game.toAbsolutePath().normalize();
        Path path = root.resolve("btw-essentials/legacy/sound").resolve(name).normalize();
        if (!path.startsWith(root)) throw new IOException("Unsafe sound path " + name);
        for (Path part = path; !part.equals(root); part = part.getParent()) {
            if (Files.isSymbolicLink(part)) throw new IOException("Symbolic link in cache path " + part);
        }
        return path;
    }
}
