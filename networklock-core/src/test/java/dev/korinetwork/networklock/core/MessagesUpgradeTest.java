package dev.korinetwork.networklock.core;

import dev.korinetwork.networklock.core.config.ConfigFiles;
import dev.korinetwork.networklock.core.config.Messages;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessagesUpgradeTest {

    @Test
    void oldFileGetsNewKeysAndKeepsItsOwnLines(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("messages.yml");
        String old = "# my comment\r\nprefix: \"&8[&cMy&8] \"\r\n\r\nmessages:\r\n  no-permission: \"&cNie masz uprawnien.\"\r\n"
                + "  reloaded: \"&aPrzeladowano.\"\r\n# trailing comment\r\n";
        Files.write(f, old.getBytes("UTF-8"));

        List<String> added = ConfigFiles.addMissingMessages(f);
        assertTrue(added.contains("about") && added.contains("notify-on") && added.contains("update-available"));
        assertFalse(added.contains("no-permission"));
        assertFalse(added.contains("prefix"));

        String now = new String(Files.readAllBytes(f), "UTF-8");
        assertTrue(now.startsWith("# my comment\r\nprefix: \"&8[&cMy&8] \"\r\n"), "user lines untouched, CRLF kept");
        assertTrue(now.contains("# trailing comment"));
        Messages m = Messages.load(f);
        assertEquals("&cNie masz uprawnien.", m.get("no-permission"));
        assertEquals("on", m.get("notify-on"));
        assertEquals(Messages.DEFAULTS.get("about"), m.get("about"), "multi-line list copied intact");

        assertTrue(ConfigFiles.addMissingMessages(f).isEmpty(), "second run adds nothing");
    }

    @Test
    void followsTheFilesIndentAndAddsAMissingSection(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("messages.yml");
        Files.write(f, "messages:\n    reloaded: \"ok\"\n".getBytes("UTF-8"));
        assertFalse(ConfigFiles.addMissingMessages(f).isEmpty());
        assertEquals("ok", Messages.load(f).get("reloaded"));
        assertTrue(new String(Files.readAllBytes(f), "UTF-8").contains("\n    status-latest:"));

        Path g = dir.resolve("other.yml");
        Files.write(g, "prefix: \"x\"\n".getBytes("UTF-8"));
        assertFalse(ConfigFiles.addMissingMessages(g).isEmpty());
        assertEquals("x", Messages.load(g).get("prefix"));
        assertEquals("off", Messages.load(g).get("notify-off"));
    }

    @Test
    void brokenFileIsLeftAlone(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("messages.yml");
        String broken = "messages:\n  reloaded: \"unclosed\n";
        Files.write(f, broken.getBytes("UTF-8"));
        assertTrue(ConfigFiles.addMissingMessages(f).isEmpty());
        assertEquals(broken, new String(Files.readAllBytes(f), "UTF-8"));
    }
}
