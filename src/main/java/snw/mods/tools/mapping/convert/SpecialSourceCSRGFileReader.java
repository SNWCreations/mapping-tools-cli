package snw.mods.tools.mapping.convert;

import net.fabricmc.mappingio.MappedElementKind;
import net.fabricmc.mappingio.MappingVisitor;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

/**
 * The mapping file reader that implements SpecialSource-styled CSRG format. <br>
 * Example: <br>
 * OldClass NewClass <br>
 * (4 spaces) [field type] [new name] -> [old name] <br>
 * (There is no extra space char after the initial 4 space char!) <br>
 * \t [old method name] [old desc] [new method name] <br>
 * (There is no extra space char after the initial \t whitespace!)
 * @author SNWCreations
 */
public class SpecialSourceCSRGFileReader {
    public static void read(Path path, String sourceNs, String targetNs, MappingVisitor visitor) throws IOException {
        read(Files.newBufferedReader(path, StandardCharsets.UTF_8), sourceNs, targetNs, visitor);
    }

    public static void read(BufferedReader reader, String sourceNs, String targetNs, MappingVisitor visitor) throws IOException {
        if (visitor.visitContent()) {
            visitor.visitNamespaces(sourceNs, Collections.singletonList(targetNs));
            String line;
            boolean currentClassSkipped = false;
            int curLine = 0;
            while ((line = reader.readLine()) != null) {
                curLine++;
                if (!line.startsWith("    ") && !line.startsWith("\t")) { // CLASS
                    if (!line.contains(" ")) {
                        throw makeInvalidException(curLine, "class name mapping line does not have space character for separating");
                    } else {
                        String[] split = line.strip().split(" ");
                        if (split.length != 2) {
                            throw makeInvalidException(curLine, "incorrect part count for class name mapping");
                        } else {
                            if (visitor.visitClass(split[0])) {
                                currentClassSkipped = false;
                                visitor.visitDstName(MappedElementKind.CLASS, 0, split[1]);
                            } else {
                                currentClassSkipped = true;
                            }
                        }
                    }
                } else if (!currentClassSkipped) {
                    String normalized = line.strip();
                    if (normalized.contains(" -> ")) { // FIELD
                        String[] split = normalized.split(" -> ");
                        if (split.length != 2) {
                            throw makeInvalidException(curLine, "incorrect part count for field declaration");
                        } else {
                            String left = split[0];
                            String right = split[1];
                            if (!left.contains(" ")) {
                                throw makeInvalidException(curLine, "broken field declaration");
                            } else {
                                String[] leftSplit = left.split(" ");
                                if (leftSplit.length != 2) {
                                    throw makeInvalidException(curLine, "broken field declaration");
                                } else {
                                    String type = leftSplit[0];
                                    String leftName = leftSplit[1];
                                    if (visitor.visitField(right, type)) {
                                        visitor.visitDstName(MappedElementKind.FIELD, 0, leftName);
                                    }
                                }
                            }
                        }
                    } else if (line.startsWith("\t")) { // METHOD
                        String[] split = normalized.split(" ");
                        if (split.length != 3) {
                            throw makeInvalidException(curLine, "incorrect part count for method declaration");
                        }
                        String leftName = split[0];
                        String leftDesc = split[1];
                        String rightName = split[2];
                        if (visitor.visitMethod(leftName, leftDesc)) {
                            visitor.visitDstName(MappedElementKind.METHOD, 0, rightName);
                        }
                    } else {
                        throw makeInvalidException(curLine, "unknown entry");
                    }
                }
            }
            visitor.visitEnd();
        }
    }

    private static IllegalArgumentException makeInvalidException(int line, String reason) {
        return new IllegalArgumentException("Invalid SpecialSource-styled CSRG file at line " + line + ": " + reason);
    }
}
