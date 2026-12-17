import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/**
 * Builds srg-id -> mojmap-name mapping from MCPConfig 1.20.1 client mappings + joined tsrg,
 * then rewrites CFR decompiled sources (which contain srg names) to mojmap names.
 */
public class MapSrg {
    static Map<String, String> classToObf = new HashMap<>();          // com.foo.Bar -> ega
    static Map<String, List<Member>> members = new HashMap<>();        // obfclass -> members

    record Member(String obfName, String obfDesc, boolean field, String srg, String mojName) {}

    public static void main(String[] args) throws Exception {
        Path base = Path.of(args[0]);      // reference\work\addons
        Path src = Path.of(args[1]);       // decompiled dir
        Path out = Path.of(args[2]);       // output dir

        parseTsrg(base.resolve("joined1201b.tsrg"));
        parseClient(base.resolve("client1201.txt"));

        // srg -> mojmap
        Map<String, String> srgNames = new HashMap<>();
        for (List<Member> list : members.values()) {
            for (Member m : list) {
                if (m.mojName != null && m.srg != null) {
                    String prev = srgNames.putIfAbsent(m.srg, m.mojName);
                    if (prev != null && !prev.equals(m.mojName)) {
                        // keep first, note conflict
                    }
                }
            }
        }
        System.out.println("srg names: " + srgNames.size());
        // manual resolutions for ids whose descriptors failed to join
        Map<String, String> manual = new HashMap<>();
        manual.put("m_22111_", "getModifier");
        manual.put("m_22120_", "removeModifier");
        manual.put("m_61124_", "setValue");
        manual.put("m_6443_", "getEntitiesOfClass");
        manual.put("m_216455_", "byName");
        manual.put("m_262792_", "byName");
        manual.put("m_233562_", "hasChild");
        manual.put("m_171324_", "getChild");
        manual.put("m_171599_", "addOrReplaceChild");
        manual.put("m_266468_", "getFromAsset");
        manual.put("m_266539_", "getFromAsset");
        manual.put("m_13906_", "getAsString");
        manual.put("m_37643_", "fromJson");
        manual.put("m_128376_", "putShort");
        manual.put("m_41622_", "hurtAndBreak");
        manual.put("m_143795_", "fixedSize");
        manual.put("m_13776_", "fromJson");
        manual.put("m_41638_", "getAttributeModifiers");
        manual.put("m_128365_", "put");
        manual.put("m_41737_", "getTagElement");
        manual.put("m_255058_", "create");
        srgNames.putAll(manual);

        // rewrite sources
        try (var stream = Files.walk(src)) {
            for (Path p : (Iterable<Path>) stream.filter(f -> f.toString().endsWith(".java"))::iterator) {
                String text = Files.readString(p, StandardCharsets.UTF_8);
                Matcher mt = Pattern.compile("\\b([mf])_(\\d+)_\\b").matcher(text);
                StringBuilder sb = new StringBuilder();
                int last = 0;
                int replaced = 0;
                while (mt.find()) {
                    String key = mt.group(1) + "_" + mt.group(2) + "_";
                    String name = srgNames.get(key);
                    if (name == null) continue;
                    sb.append(text, last, mt.start()).append(name);
                    last = mt.end();
                    replaced++;
                }
                sb.append(text.substring(last));
                Path target = out.resolve(src.relativize(p).toString());
                Files.createDirectories(target.getParent());
                Files.writeString(target, sb.toString(), StandardCharsets.UTF_8);
                if (replaced > 0) System.out.println(p.getFileName() + " -> " + replaced);
            }
        }
    }

    static void parseTsrg(Path file) throws IOException {
        String curClass = null;
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("tsrg2")) continue;
                if (!line.startsWith("\t")) {
                    String[] parts = line.trim().split(" ");
                    if (parts.length >= 2) {
                        curClass = parts[0];
                        members.computeIfAbsent(curClass, k -> new ArrayList<>());
                    }
                    continue;
                }
                String t = line.substring(1);
                if (t.startsWith("\t")) continue; // static/param lines
                String[] parts = t.trim().split(" ");
                if (parts.length < 3) continue;
                if (parts.length >= 4) {
                    // method: obf desc srg id
                    members.get(curClass).add(new Member(parts[0], parts[1], false, parts[2], null));
                } else {
                    // field: obf srg id
                    members.get(curClass).add(new Member(parts[0], null, true, parts[1], null));
                }
            }
        }
    }

    static void parseClient(Path file) throws IOException {
        // pass 1: class names
        Pattern classP0 = Pattern.compile("^(\\S+) -> (\\S+):$");
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                Matcher cm = classP0.matcher(line);
                if (cm.matches()) {
                    classToObf.put(cm.group(1).replace('.', '/'), cm.group(2));
                }
            }
        }
        String curMoj = null;
        String curObf = null;
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            Pattern classP = Pattern.compile("^(\\S+) -> (\\S+):$");
            Pattern methodP = Pattern.compile("^\\s+\\d+:\\d+:(\\S+) ([^ (]+)\\((.*)\\) -> (\\S+)$");
            Pattern fieldP = Pattern.compile("^\\s+(\\S+) ([^ (]+) -> (\\S+)$");
            while ((line = r.readLine()) != null) {
                Matcher cm = classP.matcher(line);
                if (cm.matches()) {
                    curMoj = cm.group(1).replace('.', '/');
                    curObf = cm.group(2);
                    classToObf.put(curMoj, curObf);
                    continue;
                }
                if (curMoj == null) continue;
                Matcher mm = methodP.matcher(line);
                if (mm.matches()) {
                    String ret = mm.group(1);
                    String name = mm.group(2);
                    String params = mm.group(3);
                    String obfName = mm.group(4);
                    String desc = desc(ret, params);
                    List<Member> list = members.get(curObf);
                    if (list != null) {
                        boolean done = false;
                        if (desc != null) {
                            for (int i = 0; i < list.size(); i++) {
                                Member m = list.get(i);
                                if (!m.field && m.mojName == null && m.obfName.equals(obfName) && m.obfDesc.equals(desc)) {
                                    list.set(i, new Member(m.obfName, m.obfDesc, false, m.srg, name));
                                    done = true;
                                    break;
                                }
                            }
                        }
                        if (!done) {
                            int argc = params == null || params.isBlank() ? 0 : splitParams(params).size();
                            List<Integer> hits = new ArrayList<>();
                            for (int i = 0; i < list.size(); i++) {
                                Member m = list.get(i);
                                if (!m.field && m.mojName == null && m.obfName.equals(obfName) && argCount(m.obfDesc) == argc) {
                                    hits.add(i);
                                }
                            }
                            if (hits.size() == 1) {
                                Member m = list.get(hits.get(0));
                                list.set(hits.get(0), new Member(m.obfName, m.obfDesc, false, m.srg, name));
                            }
                        }
                    }
                    continue;
                }
                Matcher fm = fieldP.matcher(line);
                if (fm.matches()) {
                    String type = fm.group(1);
                    String name = fm.group(2);
                    String obfName = fm.group(3);
                    List<Member> list = members.get(curObf);
                    if (list != null) {
                        // tsrg has no field descriptors; obf field names are unique within a class
                        for (int i = 0; i < list.size(); i++) {
                            Member m = list.get(i);
                            if (m.field && m.mojName == null && m.obfName.equals(obfName)) {
                                list.set(i, new Member(m.obfName, m.obfDesc, true, m.srg, name));
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    static String typeDescFromField(Member m) {
        return null;
    }

    static int argCount(String desc) {
        int c = 0;
        for (int i = 1; i < desc.length(); i++) {
            char ch = desc.charAt(i);
            if (ch == ')') break;
            if (ch == '[') continue;
            if (ch == 'L') {
                while (i < desc.length() && desc.charAt(i) != ';') i++;
                c++;
                continue;
            }
            c++;
        }
        return c;
    }

    static String typeDesc(String type) {
        String t = erase(type);
        if (t == null) return null;
        return toDesc(t);
    }

    static String desc(String ret, String params) {
        String r = toDesc(erase(ret));
        if (r == null) return null;
        StringBuilder sb = new StringBuilder("(");
        if (params != null && !params.isBlank()) {
            for (String p : splitParams(params)) {
                String d = toDesc(erase(p));
                if (d == null) return null;
                sb.append(d);
            }
        }
        sb.append(')').append(r);
        return sb.toString();
    }

    static List<String> splitParams(String params) {
        List<String> out = new ArrayList<>();
        int depth = 0;
        StringBuilder cur = new StringBuilder();
        for (char c : params.toCharArray()) {
            if (c == '<') depth++;
            else if (c == '>') depth--;
            if (c == ',' && depth == 0) {
                out.add(cur.toString().trim());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        if (!cur.isEmpty()) out.add(cur.toString().trim());
        return out;
    }

    static String erase(String type) {
        String t = type.trim();
        StringBuilder sb = new StringBuilder();
        int depth = 0;
        for (char c : t.toCharArray()) {
            if (c == '<') depth++;
            else if (c == '>') depth--;
            else if (depth == 0) sb.append(c);
        }
        return sb.toString().replace("...", "[]");
    }

    static String toDesc(String t) {
        int arr = 0;
        while (t.endsWith("[]")) {
            arr++;
            t = t.substring(0, t.length() - 2);
        }
        String base;
        switch (t) {
            case "void" -> base = "V";
            case "boolean" -> base = "Z";
            case "byte" -> base = "B";
            case "char" -> base = "C";
            case "short" -> base = "S";
            case "int" -> base = "I";
            case "long" -> base = "J";
            case "float" -> base = "F";
            case "double" -> base = "D";
            default -> {
                String cls = t.replace('.', '/');
                String obf = classToObf.get(cls);
                if (obf == null) return null;
                base = "L" + obf + ";";
            }
        }
        return "[".repeat(arr) + base;
    }
}
