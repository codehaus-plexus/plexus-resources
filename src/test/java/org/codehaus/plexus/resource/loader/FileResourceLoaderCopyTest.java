package org.codehaus.plexus.resource.loader;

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

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins the deprecated static {@code FileResourceLoader.getResourceAsFile} copy behavior.
 */
@SuppressWarnings("deprecation")
class FileResourceLoaderCopyTest {
    @TempDir
    Path tmp;

    private Path source() throws Exception {
        Path source = tmp.resolve("source.txt");
        Files.write(source, "source".getBytes(UTF_8));
        return source;
    }

    @Test
    void missingSourceReturnsNull() throws Exception {
        assertNull(FileResourceLoader.getResourceAsFile(tmp.resolve("nope").toString(), "x", null));
    }

    @Test
    void withoutOutputPathReturnsSourceItself() throws Exception {
        Path source = source();

        File f = FileResourceLoader.getResourceAsFile(
                source.toString(), null, tmp.resolve("out").toFile());

        assertEquals(source.toFile(), f);
        assertFalse(Files.exists(tmp.resolve("out")));
    }

    @Test
    void copiesIntoOutputDirectoryAndCreatesParents() throws Exception {
        File outDir = tmp.resolve("out").toFile();

        File f = FileResourceLoader.getResourceAsFile(source().toString(), "a/b/copy.txt", outDir);

        assertEquals(new File(outDir, "a/b/copy.txt"), f);
        assertEquals("source", new String(Files.readAllBytes(f.toPath()), UTF_8));
    }

    @Test
    void copiesToOutputPathWithoutOutputDirectory() throws Exception {
        File target = tmp.resolve("x/y/copy.txt").toFile();

        File f = FileResourceLoader.getResourceAsFile(source().toString(), target.getPath(), null);

        assertEquals(target, f);
        assertEquals("source", new String(Files.readAllBytes(f.toPath()), UTF_8));
    }

    @Test
    void overwritesExistingTarget() throws Exception {
        Path target = tmp.resolve("copy.txt");
        Files.write(target, new byte[4096]);

        FileResourceLoader.getResourceAsFile(source().toString(), "copy.txt", tmp.toFile());

        assertEquals("source", new String(Files.readAllBytes(target), UTF_8));
    }

    @Test
    void copyOntoItselfLeavesFileUntouched() throws Exception {
        Path source = source();

        File f = FileResourceLoader.getResourceAsFile(source.toString(), "source.txt", tmp.toFile());

        assertEquals(source.toFile(), f);
        assertEquals("source", new String(Files.readAllBytes(source), UTF_8));
    }

    @Test
    void targetBelowRegularFileIsReportedAsFileResourceCreationException() throws Exception {
        Path source = source();

        Assertions.assertThrows(
                FileResourceCreationException.class,
                () -> FileResourceLoader.getResourceAsFile(source.toString(), "source.txt/sub/copy.txt", tmp.toFile()));
        assertTrue(Files.isRegularFile(source));
    }
}
