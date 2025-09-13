package snw.mods.tools.mapping.reverse;

import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.util.PathConverter;
import joptsimple.util.PathProperties;
import lombok.RequiredArgsConstructor;
import net.fabricmc.mappingio.MappingReader;
import net.fabricmc.mappingio.MappingWriter;
import net.fabricmc.mappingio.adapter.MappingNsRenamer;
import net.fabricmc.mappingio.format.MappingFormat;
import net.fabricmc.mappingio.tree.MemoryMappingTree;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class MappingReverser {
    private final Path inputPath;
    private final Path outputPath;

    public void run() throws IOException {
        MemoryMappingTree original = new MemoryMappingTree();
        MappingFormat format = MappingReader.detectFormat(inputPath);
        if (format == null) {
            throw new IllegalArgumentException("Unknown mapping format");
        }
        MappingReader.read(inputPath, format, original);
        String srcNamespace = original.getSrcNamespace();
        if (srcNamespace == null) {
            throw new IllegalArgumentException("No source namespace defined");
        }
        List<String> dstNamespaces = original.getDstNamespaces();
        if (dstNamespaces.size() > 1) {
            throw new IllegalArgumentException("Too many namespaces");
        }
        String dstNamespace = dstNamespaces.get(0);
        Map<String, String> renameMap = Map.of(srcNamespace, dstNamespace, dstNamespace, srcNamespace);

        MemoryMappingTree updated = new MemoryMappingTree();
        MappingNsRenamer nsRenamer = new MappingNsRenamer(updated, renameMap);
        original.accept(nsRenamer);

        MappingWriter writer = MappingWriter.create(outputPath, format);
        updated.accept(writer);
    }

    public static void main(String[] args) throws IOException {
        OptionParser optionParser = new OptionParser();
        ArgumentAcceptingOptionSpec<Path> inputOption = optionParser.accepts("input").withRequiredArg().withValuesConvertedBy(new PathConverter(PathProperties.READABLE)).required();
        ArgumentAcceptingOptionSpec<Path> outputOption = optionParser.accepts("output").withRequiredArg().withValuesConvertedBy(new PathConverter(PathProperties.NOT_EXISTING)).required();

        if (args.length == 0) {
            optionParser.printHelpOn(System.out);
            return;
        }

        OptionSet optionSet = optionParser.parse(args);

        Path input = optionSet.valueOf(inputOption);
        Path output = optionSet.valueOf(outputOption);

        MappingReverser reverser = new MappingReverser(input, output);
        reverser.run();
    }
}
