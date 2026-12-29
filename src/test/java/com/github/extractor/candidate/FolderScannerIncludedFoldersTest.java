package com.github.extractor.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.github.extractor.configuration.Configuration;
import com.github.extractor.models.Candidate;
import com.github.extractor.models.ConfigFolder;

class FolderScannerIncludedFoldersTest {

    @TempDir
    Path temporaryDirectory;

    private Configuration previousConfiguration;
    private ConfigFolder folders;

    @BeforeEach
    void setUp() throws Exception {
        previousConfiguration = Configuration.getInstance();
        Path input = Files.createDirectory(temporaryDirectory.resolve("input"));
        Path output = Files.createDirectory(temporaryDirectory.resolve("output"));
        folders = new ConfigFolder(input.toString(), output.toString());
        new Configuration(List.of("mkv", "srt"), List.of("sample", "proof"),
                List.of("sub", "Sub", "subs"), List.of(folders), null, true, true, false, true);
    }

    @AfterEach
    void restoreConfiguration() {
        Configuration.setInstance(previousConfiguration);
    }

    @Test
    void includedFolderAtInputRootIsProcessedOnlyOnce() throws Exception {
        assertSingleSource("subs/movie.mkv", folders.getOutputFolder());
    }

    @Test
    void includedSubtitlesStayWithTheirRelease() throws Exception {
        assertSingleSource("Movie/subs/movie.srt", new File(folders.getOutputFolder(), "Movie"));
    }

    @Test
    void ordinaryReleaseStillGetsItsOwnFolder() throws Exception {
        assertSingleSource("Movie/movie.mkv", new File(folders.getOutputFolder(), "Movie"));
    }

    @Test
    void multisubsReleaseArchiveKeepsItsOwnTargetFolder() throws Exception {
        assertSingleSource("Movie.MULTISUBS.1080p/movie.rar",
                new File(folders.getOutputFolder(), "Movie.MULTISUBS.1080p"));
    }

    @Test
    void uppercaseIncludedSubtitlesStayWithTheirRelease() throws Exception {
        assertSingleSource("Movie/Subs/movie.srt", new File(folders.getOutputFolder(), "Movie"));
    }

    private void assertSingleSource(String relativeSource, File expectedTarget) throws Exception {
        Path source = folders.getInputFolder().toPath().resolve(relativeSource);
        Files.createDirectories(source.getParent());
        Files.writeString(source, "test content");
        // CandidateFactory skips directories written to during the last ten seconds.
        for (Path directory = source.getParent(); directory != null; directory = directory.getParent()) {
            Files.setLastModifiedTime(directory, FileTime.fromMillis(0));
            if (directory.equals(folders.getInputFolder().toPath())) {
                break;
            }
        }

        FolderScanner scanner = new FolderScanner();
        scanner.scanFolders(folders);

        List<Candidate> candidates = scanner.getCandidates();
        assertEquals(1, candidates.size(), "Each source should belong to only one candidate");
        if (relativeSource.endsWith(".rar")) {
            assertEquals(List.of(source.toFile()), candidates.get(0).filesToUnrar);
            assertEquals(List.of(), candidates.get(0).filesToCopy);
        } else {
            assertEquals(List.of(source.toFile()), candidates.get(0).filesToCopy);
        }
        assertEquals(expectedTarget.toPath().normalize(), candidates.get(0).targetDir.toPath().normalize());
    }
}
