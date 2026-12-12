package org.codehaus.plexus.resource.loader;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JarHolderTest {
    @TempDir
    Path tempDir;

    private JarHolder holder() throws IOException {
        Path jar = tempDir.resolve("entries.jar");
        try (OutputStream out = Files.newOutputStream(jar);
                JarOutputStream jarOut = new JarOutputStream(out)) {
            jarOut.putNextEntry(new ZipEntry("dir/"));
            jarOut.closeEntry();
            for (String name : new String[] {"dir/a.txt", "b.txt"}) {
                jarOut.putNextEntry(new ZipEntry(name));
                jarOut.write(name.getBytes(StandardCharsets.UTF_8));
                jarOut.closeEntry();
            }
        }
        return new JarHolder("jar:" + jar.toUri() + "!/");
    }

    @Test
    void entryMapListsFilesOnly() throws Exception {
        JarHolder holder = holder();
        Map<String, String> map = holder.getEntryMap();
        Map<String, String> expected = new HashMap<>();
        expected.put("dir/a.txt", holder.getUrlPath());
        expected.put("b.txt", holder.getUrlPath());
        assertEquals(expected, map);
    }

    @Test
    @SuppressWarnings("deprecation")
    void deprecatedEntriesHaveSameContent() throws Exception {
        JarHolder holder = holder();
        assertEquals(holder.getEntryMap(), holder.getEntries());
    }
}
