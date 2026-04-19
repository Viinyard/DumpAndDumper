package dev.vinyard.dumpanddumper;

import org.apache.maven.artifact.DefaultArtifact;
import org.apache.maven.artifact.handler.DefaultArtifactHandler;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.project.MavenProject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PackageDumpMojo}.
 */
class PackageDumpMojoTest {

    @TempDir
    Path testDir;

    private PackageDumpMojo mojo;

    @BeforeEach
    void setUp() {
        mojo = new PackageDumpMojo();
    }

    /**
     * Tests that execute() throws a MojoExecutionException when the dump file does not exist.
     */
    @Test
    void executeThrowsWhenDumpFileNotFound() throws Exception {
        setField(mojo, "outputDirectory", testDir.toFile());
        setField(mojo, "outputFile", "dump.sql");
        setField(mojo, "project", createProject());

        MojoExecutionException ex = assertThrows(MojoExecutionException.class, () -> mojo.execute());
        assertTrue(ex.getMessage().contains("Dump file not found"));
    }

    /**
     * Tests that execute() sets the dump file as the main project artifact when the file exists.
     */
    @Test
    void executeSetsArtifactWhenDumpFileExists() throws Exception {
        File dumpFile = testDir.resolve("dump.sql").toFile();
        Files.writeString(dumpFile.toPath(), "-- test dump content\nCREATE TABLE test (id int);");

        MavenProject project = createProject();

        setField(mojo, "outputDirectory", testDir.toFile());
        setField(mojo, "outputFile", "dump.sql");
        setField(mojo, "artifactType", "sql");
        setField(mojo, "project", project);

        mojo.execute();

        assertNotNull(project.getArtifact().getFile(), "Artifact file should be set");
        assertEquals(dumpFile.getAbsolutePath(), project.getArtifact().getFile().getAbsolutePath());
    }

    /**
     * Tests with a custom output file name.
     */
    @Test
    void executeWithCustomFileName() throws Exception {
        String customName = "my-custom-dump.sql";
        File customDumpFile = testDir.resolve(customName).toFile();
        Files.writeString(customDumpFile.toPath(), "-- custom dump");

        MavenProject project = createProject();

        setField(mojo, "outputDirectory", testDir.toFile());
        setField(mojo, "outputFile", customName);
        setField(mojo, "artifactType", "sql");
        setField(mojo, "project", project);

        mojo.execute();

        assertEquals(customDumpFile.getAbsolutePath(), project.getArtifact().getFile().getAbsolutePath());
    }

    /**
     * Creates a MavenProject with a proper artifact set.
     */
    private static MavenProject createProject() {
        MavenProject project = new MavenProject();
        project.setGroupId("dev.vinyard.test");
        project.setArtifactId("test");
        project.setVersion("1.0");
        project.setArtifact(new DefaultArtifact("dev.vinyard.test", "test", "1.0", null, "sql", null, new DefaultArtifactHandler("sql")));
        return project;
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy");
    }
}

