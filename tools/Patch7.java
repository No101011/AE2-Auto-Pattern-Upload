import java.nio.file.*;
import java.util.zip.ZipFile;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;

public final class Patch7 {
    static final String ROOT = "com/gali/ae2_auto_pattern_upload/";
    static final String CATALOG = ROOT + "util/ProviderCatalog";

    static void redirect(ZipFile source, String type, String method) throws Exception {
        String path = ROOT + type + ".class";
        ClassNode c = new ClassNode();
        ClassReader reader = new ClassReader(source.getInputStream(source.getEntry(path)));
        reader.accept(c, 0);
        int matches = 0;
        for (MethodNode m : c.methods) {
            if (!m.name.equals(method)) continue;
            for (AbstractInsnNode ins : m.instructions) {
                if (ins instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC
                        && call.owner.equals(CATALOG) && call.name.equals("collect")
                        && call.desc.equals("(Lappeng/api/networking/IGrid;)Ljava/util/List;")) {
                    call.owner = ROOT + "util/UploadTargets";
                    matches++;
                }
            }
        }
        if (matches != 1) throw new AssertionError(path + " unexpected calls: " + matches);
        ClassWriter out = new ClassWriter(reader, 0);
        c.accept(out);
        Path dest = Path.of("classes", path);
        Files.createDirectories(dest.getParent());
        Files.write(dest, out.toByteArray());
    }

    public static void main(String[] args) throws Exception {
        try (ZipFile source = new ZipFile(args[0])) {
            redirect(source, "network/provider/RequestProvidersListPacket$Handler", "onMessage");
            redirect(source, "network/InstallCapacityCardPacket$Handler", "refreshProvidersList");
            redirect(source, "network/upload/AutoUploadPatternPacket$Handler", "findMatchingProvider");
            // Recheck on manual upload and card installation if the list is already open.
            redirect(source, "util/ProviderCatalog", "findById");
        }
    }
}
