package snw.mods.tools.mapping.convert;

import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import joptsimple.util.EnumConverter;
import joptsimple.util.PathConverter;
import joptsimple.util.PathProperties;
import lombok.RequiredArgsConstructor;
import net.fabricmc.mappingio.MappingReader;
import net.fabricmc.mappingio.MappingWriter;
import net.fabricmc.mappingio.format.MappingFormat;
import net.fabricmc.mappingio.tree.MemoryMappingTree;

import java.io.IOException;
import java.nio.file.Path;

@RequiredArgsConstructor
public class MappingConverter {
    private final Path inputPath;
    private final Path outputPath;
    private final MappingFormat targetFormat;
    private final boolean inputIsSpecialSourceFormat;

    public void run() throws IOException {
        MemoryMappingTree input = new MemoryMappingTree();
        if (inputIsSpecialSourceFormat) {
            SpecialSourceCSRGFileReader.read(inputPath, "source", "target", input);
        } else {
            MappingReader.read(inputPath, input);
        }
        if (!targetFormat.hasWriter) {
            throw new IllegalArgumentException("Target format " + targetFormat + " is not supported because it does not have writer implemented");
        }
        MappingWriter writer = MappingWriter.create(outputPath, targetFormat);
        input.accept(writer);
    }

    public static void main(String[] args) throws IOException {
        OptionParser optionParser = new OptionParser();
        ArgumentAcceptingOptionSpec<Path> inputOption = optionParser.accepts("input", "The input mapping file").withRequiredArg().withValuesConvertedBy(new PathConverter(PathProperties.READABLE)).required();
        ArgumentAcceptingOptionSpec<Path> outputOption = optionParser.accepts("output", "The output mapping file path").withRequiredArg().withValuesConvertedBy(new PathConverter(PathProperties.NOT_EXISTING)).required();
        ArgumentAcceptingOptionSpec<MappingFormat> toFormatOption = optionParser.accepts("to-format").withRequiredArg().withValuesConvertedBy(new EnumConverter<>(MappingFormat.class) {}).required();
        OptionSpec<Void> inputIsSpecialSourceFormatOption = optionParser.accepts("input-is-ss-format");

        if (args.length == 0) {
            optionParser.printHelpOn(System.out);
            return;
        }

        OptionSet optionSet = optionParser.parse(args);
        Path inputPath = optionSet.valueOf(inputOption);
        Path outputPath = optionSet.valueOf(outputOption);
        MappingFormat toFormat = optionSet.valueOf(toFormatOption);
        boolean inputIsSSFormat = optionSet.has(inputIsSpecialSourceFormatOption);

        MappingConverter converter = new MappingConverter(inputPath, outputPath, toFormat, inputIsSSFormat);

        converter.run();
    }
}
