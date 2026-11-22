import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Patches createdelightcore's PathPackResourcesMixin so that the invalid-resource-path
 * filter is skipped while the mod config spec is not loaded yet.
 *
 * Only the cdc$filterKnownInvalidPaths method entry is modified: an isLoaded() guard is
 * prepended, jumping to the existing "stream.forEach(action)" branch when the spec is
 * not loaded. No other class or entry is touched.
 */
public final class PatchCdc {
    private static final String TARGET =
            "io/github/jasonsimpart/mixin/resourcepack/PathPackResourcesMixin";
    private static final String SPEC_OWNER = "io/github/jasonsimpart/Config";
    private static final String SPEC_DESC = "Lnet/neoforged/neoforge/common/ModConfigSpec;";
    private static final String SPEC_INTERNAL = "net/neoforged/neoforge/common/ModConfigSpec";

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("usage: PatchCdc <source.jar> <output.jar>");
            System.exit(2);
        }
        File source = new File(args[0]);
        File output = new File(args[1]);
        boolean patched = false;

        try (JarFile jar = new JarFile(source); JarOutputStream out = new JarOutputStream(new FileOutputStream(output))) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                byte[] data;
                try (InputStream in = jar.getInputStream(entry)) {
                    data = in.readAllBytes();
                }
                if ((TARGET + ".class").equals(entry.getName())) {
                    data = patch(data);
                    patched = true;
                }
                JarEntry copy = new JarEntry(entry.getName());
                copy.setTime(entry.getTime());
                out.putNextEntry(copy);
                out.write(data);
                out.closeEntry();
            }
        }

        if (!patched) {
            throw new IllegalStateException("target mixin class not found in jar");
        }
        System.out.println("patched: " + output.getAbsolutePath() + " (" + output.length() + " bytes)");
    }

    private static byte[] patch(byte[] classBytes) {
        ClassNode node = new ClassNode();
        new ClassReader(classBytes).accept(node, 0);

        boolean found = false;
        for (MethodNode method : node.methods) {
            if (!"cdc$filterKnownInvalidPaths".equals(method.name)) {
                continue;
            }
            // The first IFEQ of the method is the config check of the original code; its
            // target is the unfiltered "stream.forEach(action)" branch.
            LabelNode unfiltered = null;
            for (AbstractInsnNode insn : method.instructions) {
                if (insn.getOpcode() == Opcodes.IFEQ) {
                    unfiltered = ((JumpInsnNode) insn).label;
                    break;
                }
            }
            if (unfiltered == null) {
                throw new IllegalStateException("config check branch not found");
            }

            InsnList guard = new InsnList();
            guard.add(new FieldInsnNode(Opcodes.GETSTATIC, SPEC_OWNER, "SPEC", SPEC_DESC));
            guard.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, SPEC_INTERNAL, "isLoaded", "()Z", false));
            guard.add(new JumpInsnNode(Opcodes.IFEQ, unfiltered));
            method.instructions.insert(guard);
            found = true;
        }

        if (!found) {
            throw new IllegalStateException("cdc$filterKnownInvalidPaths method not found");
        }

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }
}
