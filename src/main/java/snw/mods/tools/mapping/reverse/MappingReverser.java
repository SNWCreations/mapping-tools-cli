package snw.mods.tools.mapping.reverse;

import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.util.EnumConverter;
import joptsimple.util.PathConverter;
import joptsimple.util.PathProperties;
import lombok.RequiredArgsConstructor;
import net.neoforged.srgutils.IMappingFile;

import java.io.IOException;
import java.nio.file.Path;

@RequiredArgsConstructor
public class MappingReverser {
    private final Path inputPath;
    private final Path outputPath;
    private final IMappingFile.Format format;

    public void run() throws IOException {
        final IMappingFile mapping = IMappingFile.load(inputPath.toFile());
        mapping.write(outputPath, format, true);
    }

    public static void main(String[] args) throws IOException {
        OptionParser optionParser = new OptionParser();
        ArgumentAcceptingOptionSpec<Path> inputOption = optionParser.accepts("input").withRequiredArg().withValuesConvertedBy(new PathConverter(PathProperties.READABLE)).required();
        ArgumentAcceptingOptionSpec<Path> outputOption = optionParser.accepts("output").withRequiredArg().withValuesConvertedBy(new PathConverter(PathProperties.NOT_EXISTING)).required();
        ArgumentAcceptingOptionSpec<IMappingFile.Format> formatOption = optionParser.accepts("to-format").withRequiredArg().withValuesConvertedBy(new EnumConverter<IMappingFile.Format>(IMappingFile.Format.class) {}).required();

        if (args.length == 0) {
            optionParser.printHelpOn(System.out);
            return;
        }

        OptionSet optionSet = optionParser.parse(args);

        Path input = optionSet.valueOf(inputOption);
        Path output = optionSet.valueOf(outputOption);
        final IMappingFile.Format formatValue = optionSet.valueOf(formatOption);

        MappingReverser reverser = new MappingReverser(input, output, formatValue);
        reverser.run();
    }
}
