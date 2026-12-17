import java.nio.file.*;
import java.util.Arrays;
import net.fabricmc.tinyremapper.*;
import net.fabricmc.tinyremapper.extension.mixin.MixinExtension;

class Remap {
    public static void main(String[] args) throws Exception {
        Path input = Path.of(args[0]), output = Path.of(args[1]);
        Files.deleteIfExists(output);
        var builder = TinyRemapper.newRemapper().threads(2)
            .withMappings(TinyUtils.createTinyMappingProvider(Path.of(args[2]), args[3], args[4]));
        if (args[3].equals("named")) builder.extension(new MixinExtension());
        var remapper = builder.build();
        try (var out = new OutputConsumerPath.Builder(output).build()) {
            out.addNonClassFiles(input, NonClassCopyMode.FIX_META_INF, remapper);
            remapper.readClassPath(Arrays.stream(args).skip(5).map(Path::of).toArray(Path[]::new));
            remapper.readInputs(input);
            remapper.apply(out);
        } finally {
            remapper.finish();
        }
    }
}
