package dev.korinetwork.networklock.core.config;

import dev.korinetwork.networklock.core.Keys;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Creates the two user-facing files and the proxy key, never overwriting what an administrator wrote. */
public final class ConfigFiles {

    public static final String CONFIG = "config.yml";
    public static final String MESSAGES = "messages.yml";

    /** Matches only the unset key line in the shipped proxy template. */
    private static final Pattern EMPTY_KEY = Pattern.compile("(?m)^(\\s*key:[ \\t]*)\"\"[ \\t]*$");

    private ConfigFiles() {}

    /** Copies {@code /defaults/<side>/<name>} into the data folder when the file does not exist yet. */
    public static Path ensure(Path dataDir, String side, String name) throws IOException {
        Files.createDirectories(dataDir);
        Path target = dataDir.resolve(name);
        if (Files.exists(target)) return target;
        writeAtomically(target, bundled(side, name));
        restrictPermissions(target);
        return target;
    }

    private static String bundled(String side, String name) throws IOException {
        try (InputStream in = ConfigFiles.class.getResourceAsStream("/defaults/" + side + "/" + name)) {
            if (in == null) throw new IOException("missing bundled default " + side + "/" + name);
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            for (int n; (n = in.read(chunk)) != -1; ) buf.write(chunk, 0, n);
            return new String(buf.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static final Pattern MESSAGE_KEY = Pattern.compile("^  ([a-z-]+):.*");
    private static final Pattern MESSAGES_LINE = Pattern.compile("^messages:\\s*(#.*)?$");

    /**
     * Adds messages a newer version introduced to an existing proxy messages.yml, copied with their
     * comments from the bundled default. Lines already in the file are never changed. Returns the
     * keys added; nothing is written if the file is invalid or the result would not parse.
     */
    public static List<String> addMissingMessages(Path file) throws IOException {
        ConfigTree tree;
        try {
            tree = ConfigTree.load(file);
        } catch (ConfigException e) {
            return Collections.emptyList(); // the reload reports it
        }
        Object section = tree.raw("messages");
        if (section != null && !(section instanceof Map)) return Collections.emptyList();

        // Each default message with the comment lines right above it, in the default file's order.
        List<String> defaults = Arrays.asList(bundled("proxy", MESSAGES).split("\r?\n", -1));
        Map<String, List<String>> blocks = new LinkedHashMap<>();
        for (int i = 0; i < defaults.size(); i++) {
            Matcher m = MESSAGE_KEY.matcher(defaults.get(i));
            if (!m.matches()) continue;
            int start = i;
            while (start > 0 && defaults.get(start - 1).trim().startsWith("#")) start--;
            int end = i + 1;
            while (end < defaults.size() && defaults.get(end).startsWith("    ")) end++;
            blocks.put(m.group(1), defaults.subList(start, end));
        }
        List<String> added = new ArrayList<>();
        List<String> insert = new ArrayList<>();
        for (Map.Entry<String, List<String>> b : blocks.entrySet()) {
            if (section != null && ((Map<?, ?>) section).containsKey(b.getKey())) continue;
            added.add(b.getKey());
            insert.addAll(b.getValue());
        }
        boolean prefixMissing = tree.raw("prefix") == null;
        if (added.isEmpty() && !prefixMissing) return added;

        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        String nl = text.contains("\r\n") ? "\r\n" : "\n";
        List<String> lines = new ArrayList<>(Arrays.asList(text.split("\r?\n", -1)));
        if (!insert.isEmpty()) {
            int header = -1;
            for (int i = 0; i < lines.size(); i++) if (MESSAGES_LINE.matcher(lines.get(i)).matches()) header = i;
            if (header < 0) {
                if (!lines.get(lines.size() - 1).isEmpty()) lines.add("");
                lines.add("messages:");
                lines.addAll(insert);
            } else {
                String indent = "  "; // keep the file's own indent for the section
                int last = header;
                for (int i = header + 1; i < lines.size(); i++) {
                    String l = lines.get(i);
                    if (l.trim().isEmpty() || l.trim().startsWith("#")) continue;
                    if (!Character.isWhitespace(l.charAt(0))) break;
                    if (last == header) indent = l.substring(0, l.length() - l.replaceAll("^\\s+", "").length());
                    last = i;
                }
                List<String> shifted = new ArrayList<>();
                for (String l : insert) {
                    shifted.add(l.startsWith("    ") ? indent + indent + l.substring(4) : indent + l.substring(2));
                }
                lines.addAll(last + 1, shifted);
            }
        }
        if (prefixMissing) {
            lines.add(0, "prefix: \"" + Messages.DEFAULTS.get("prefix") + "\"");
            added.add(0, "prefix");
        }
        String updated = String.join(nl, lines);
        try {
            ConfigTree after = ConfigTree.parse(updated, file.getFileName().toString());
            for (String key : added) {
                if (after.raw(key.equals("prefix") ? "prefix" : "messages." + key) == null) return Collections.emptyList();
            }
        } catch (ConfigException e) {
            return Collections.emptyList();
        }
        writeAtomically(file, updated);
        restrictPermissions(file);
        return added;
    }

    /**
     * Writes a freshly generated key into a proxy config whose {@code security.key} is still
     * the empty template value. Returns true if a key was generated. Existing keys, env/file
     * references and edited files are left untouched.
     */
    public static boolean generateProxyKeyIfUnset(Path config) throws IOException {
        String text = new String(Files.readAllBytes(config), StandardCharsets.UTF_8);
        Matcher m = EMPTY_KEY.matcher(text);
        if (!m.find()) return false;
        String updated = text.substring(0, m.start()) + m.group(1) + "\"" + Keys.generate() + "\"" + text.substring(m.end());
        writeAtomically(config, updated);
        restrictPermissions(config);
        return true;
    }

    private static void writeAtomically(Path target, String content) throws IOException {
        Path tmp = Files.createTempFile(target.getParent(), ".networklock", ".tmp");
        try {
            restrictPermissions(tmp);
            Files.write(tmp, content.getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    /** Owner read/write only, where the filesystem supports POSIX permissions. */
    static void restrictPermissions(Path file) {
        if (!FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) return;
        try {
            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"));
        } catch (IOException | UnsupportedOperationException ignored) {
            // best effort: some mounts (e.g. container volumes) reject chmod
        }
    }

    /** True if group or others can read a file holding secrets (POSIX only). */
    public static boolean isWorldOrGroupReadable(Path file) {
        if (!FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) return false;
        try {
            String perms = PosixFilePermissions.toString(Files.getPosixFilePermissions(file));
            return perms.charAt(3) == 'r' || perms.charAt(6) == 'r';
        } catch (IOException | UnsupportedOperationException e) {
            return false;
        }
    }
}
