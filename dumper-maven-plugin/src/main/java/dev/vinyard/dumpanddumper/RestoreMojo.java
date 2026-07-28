package dev.vinyard.dumpanddumper;

import dev.vinyard.dumpanddumper.autoconfigure.DumperAutoConfiguration;
import dev.vinyard.dumpanddumper.core.CommandService;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLProperties;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLRestoreService;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Goal that restores a PostgreSQL database from a dump file by booting a
 * minimal Spring context and invoking {@link PostgreSQLRestoreService#restore()}.
 *
 * <p>The dump file is expected to be present in the project's build directory
 * (e.g. produced by the {@code dump} goal or resolved from the Maven repository).
 * Bound to the {@code pre-integration-test} phase by default so the database is
 * restored before integration tests run.</p>
 */
@Mojo(name = "restore", defaultPhase = LifecyclePhase.PRE_INTEGRATION_TEST)
public class RestoreMojo extends AbstractMojo {

    /**
     * Directory where the dump file is located. Defaults to the project build directory.
     */
    @Parameter(defaultValue = "${project.build.directory}", property = "dumper.outputDir", required = true)
    private File outputDirectory;

    /**
     * Name of the dump file to restore. Defaults to {@code dump.sql}.
     */
    @Parameter(defaultValue = "dump.sql", property = "dumper.inputFile")
    private String inputFile;

    /**
     * PostgreSQL server host.
     */
    @Parameter(defaultValue = "localhost", property = "dumper.host")
    private String host;

    /**
     * PostgreSQL server port.
     */
    @Parameter(defaultValue = "5432", property = "dumper.port")
    private int port;

    /**
     * PostgreSQL username.
     */
    @Parameter(defaultValue = "postgres", property = "dumper.username")
    private String username;

    /**
     * PostgreSQL password.
     */
    @Parameter(defaultValue = "postgres", property = "dumper.password")
    private String password;

    /**
     * PostgreSQL database to connect to during restore.
     */
    @Parameter(defaultValue = "postgres", property = "dumper.database")
    private String database;

    @Override
    public void execute() throws MojoExecutionException {
        Path dumpPath = outputDirectory.toPath().resolve(inputFile);

        if (!Files.exists(dumpPath)) {
            throw new MojoExecutionException(
                    "Dump file not found: " + dumpPath.toAbsolutePath()
                            + ". Make sure the dump file is present in the output directory.");
        }

        getLog().info("Starting mini Spring context to execute restore...");

        PostgreSQLProperties props = getProperties(dumpPath);

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(DumperAutoConfiguration.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .initializers(applicationContext -> {
                    applicationContext.getBeanFactory().registerSingleton("postgresProperties", props);
                })
                .run()) {

            PostgreSQLRestoreService restoreService = ctx.getBean(PostgreSQLRestoreService.class);
            CommandService.CommandResult result = restoreService.restore();

            if (result.timedOut()) {
                throw new MojoExecutionException("Restore command timed out.");
            }

            if (result.exitCode() != 0) {
                throw new MojoExecutionException(
                        "Restore command failed with exit code " + result.exitCode() + ": " + result.stderr());
            }

            getLog().info("Restore completed successfully from: " + dumpPath);

        } catch (MojoExecutionException e) {
            throw e;
        } catch (IOException e) {
            throw new MojoExecutionException("Failed to execute restore command", e);
        } catch (Exception e) {
            throw new MojoExecutionException("Failed to start Spring context or execute restore", e);
        }
    }

    private @NonNull PostgreSQLProperties getProperties(Path dumpPath) {
        PostgreSQLProperties props = new PostgreSQLProperties();
        props.setHost(host);
        props.setPort(port);
        props.setUsername(username);
        props.setPassword(password);
        props.setDatabase(database);
        props.setInputFile(dumpPath.toAbsolutePath().toString());
        return props;
    }
}
