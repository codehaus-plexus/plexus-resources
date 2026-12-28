package org.codehaus.plexus.resource;

/*
 * The MIT License
 *
 * Copyright (c) 2004, The Codehaus
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to
 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies
 * of the Software, and to permit persons to whom the Software is furnished to do
 * so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

import org.codehaus.plexus.resource.loader.FileResourceCreationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins how {@link DefaultResourceManager} writes resources to files.
 */
class DefaultResourceManagerFileCreationTest {
    private static final byte[] CONTENT = "some content\n".getBytes(UTF_8);

    @TempDir
    Path tmp;

    private final DefaultResourceManager manager = new DefaultResourceManager(Collections.emptyMap());

    /** A resource that has no file and is read from memory. */
    private static class MemoryResource implements PlexusResource {
        private final byte[] bytes;

        MemoryResource(byte[] bytes) {
            this.bytes = bytes;
        }

        @Override
        public File getFile() {
            return null;
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return new ByteArrayInputStream(bytes);
        }

        @Override
        public String getName() {
            return "memory";
        }

        @Override
        public URI getURI() {
            return null;
        }

        @Override
        public URL getURL() {
            return null;
        }
    }

    /** A resource that has no file and fails to open. */
    private static class BrokenResource extends MemoryResource {
        BrokenResource() {
            super(new byte[0]);
        }

        @Override
        public InputStream getInputStream() throws IOException {
            throw new IOException("cannot open");
        }
    }

    @Test
    void createResourceAsFileCreatesMissingParentDirectories() throws Exception {
        File out = tmp.resolve("a/b/c/out.txt").toFile();

        manager.createResourceAsFile(new MemoryResource(CONTENT), out);

        assertArrayEqualsContent(out.toPath());
    }

    @Test
    void createResourceAsFileOverwritesAndTruncatesExistingFile() throws Exception {
        Path out = tmp.resolve("out.txt");
        Files.write(out, new byte[4096]);

        manager.createResourceAsFile(new MemoryResource(CONTENT), out.toFile());

        assertArrayEqualsContent(out);
    }

    @Test
    void createResourceAsFileCopiesLargeContent() throws Exception {
        byte[] big = new byte[100_000];
        for (int i = 0; i < big.length; i++) {
            big[i] = (byte) (i * 31);
        }
        Path out = tmp.resolve("big.bin");

        manager.createResourceAsFile(new MemoryResource(big), out.toFile());

        assertArrayEquals(big, Files.readAllBytes(out));
    }

    @Test
    void createResourceAsFileReportsUncreatableParentDirectory() throws Exception {
        Path blocker = tmp.resolve("blocker");
        Files.write(blocker, CONTENT);

        assertThrows(
                FileResourceCreationException.class,
                () -> manager.createResourceAsFile(
                        new MemoryResource(CONTENT),
                        blocker.resolve("sub/out.txt").toFile()));
    }

    @Test
    void createResourceAsFileReportsUnreadableResource() {
        assertThrows(
                FileResourceCreationException.class,
                () -> manager.createResourceAsFile(
                        new BrokenResource(), tmp.resolve("out.txt").toFile()));
    }

    @Test
    void getResourceAsFileUsesTempFileInOutputDirectory() throws Exception {
        File dir = tmp.resolve("not/yet/there").toFile();
        manager.setOutputDirectory(dir);

        File f = manager.getResourceAsFile(new MemoryResource(CONTENT));

        f.deleteOnExit();
        assertEquals(dir, f.getParentFile());
        assertTrue(f.getName().startsWith("plexus-resources"), f.getName());
        assertTrue(f.getName().endsWith("tmp"), f.getName());
        assertArrayEqualsContent(f.toPath());
    }

    @Test
    void getResourceAsFileUsesSystemTempDirectoryWithoutOutputDirectory() throws Exception {
        File f = manager.getResourceAsFile(new MemoryResource(CONTENT));

        f.deleteOnExit();
        assertEquals(new File(System.getProperty("java.io.tmpdir")), f.getParentFile());
        assertTrue(f.getName().startsWith("plexus-resources"), f.getName());
        assertArrayEqualsContent(f.toPath());
    }

    @Test
    void getResourceAsFileReturnsDistinctFilesOnEachCall() throws Exception {
        manager.setOutputDirectory(tmp.toFile());

        File first = manager.getResourceAsFile(new MemoryResource(CONTENT));
        File second = manager.getResourceAsFile(new MemoryResource(CONTENT));

        first.deleteOnExit();
        second.deleteOnExit();
        assertFalse(first.equals(second));
    }

    @Test
    void getResourceAsFileReportsUnreadableResource() {
        manager.setOutputDirectory(tmp.toFile());

        assertThrows(FileResourceCreationException.class, () -> manager.getResourceAsFile(new BrokenResource()));
    }

    @Test
    void getResourceAsFileReportsUncreatableOutputDirectory() throws Exception {
        Path blocker = tmp.resolve("blocker");
        Files.write(blocker, CONTENT);
        manager.setOutputDirectory(blocker.resolve("sub").toFile());

        assertThrows(FileResourceCreationException.class, () -> manager.getResourceAsFile(new MemoryResource(CONTENT)));
    }

    private static void assertArrayEqualsContent(Path path) throws IOException {
        assertArrayEquals(CONTENT, Files.readAllBytes(path));
    }
}
