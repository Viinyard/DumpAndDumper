package dev.vinyard.dumpanddumper;

import dev.vinyard.dumpanddumper.autoconfigure.DumperAutoConfiguration;
import dev.vinyard.dumpanddumper.core.CommandService;
import dev.vinyard.dumpanddumper.core.DumpService;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLDumpService;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLProperties;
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
 * Goal that generates a database dump by booting a minimal Spring context
 * and invoking {@link DumpService#execute()}.
 *
 * <p>Bound to the {@code compile} phase by default so the dump file is
 * produced as if it were compiled output.</p>
 */
@Mojo(name = "dump", defaultPhase = LifecyclePhase.COMPILE)
public class DumperMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project.build.directory}", property = "dumper.outputDir", required = true)
    private File outputDirectory;

    @Parameter(defaultValue = "dump.sql", property = "dumper.outputFile")
    private String outputFile;

    @Parameter(defaultValue = "localhost", property = "dumper.host")
    private String host;

    @Parameter(defaultValue = "5432", property = "dumper.port")
    private int port;

    @Parameter(defaultValue = "postgres", property = "dumper.username")
    private String username;

    @Parameter(defaultValue = "postgres", property = "dumper.password")
    private String password;

    @Parameter(defaultValue = "false", property = "dumper.globalsOnly")
    private boolean globalsOnly;

    @Parameter(defaultValue = "false", property = "dumper.rolesOnly")
    private boolean rolesOnly;

    @Parameter(defaultValue = "false", property = "dumper.tablespacesOnly")
    private boolean tablespacesOnly;

    @Parameter(defaultValue = "false", property = "dumper.noPrivileges")
    private boolean noPrivileges;

    @Parameter(defaultValue = "false", property = "dumper.noOwner")
    private boolean noOwner;

    @Parameter(defaultValue = "false", property = "dumper.clean")
    private boolean clean;

    @Parameter(defaultValue = "false", property = "dumper.ifExists")
    private boolean ifExists;

    @Parameter(defaultValue = "false", property = "dumper.inserts")
    private boolean inserts;

    @Override
    public void execute() throws MojoExecutionException {
        if (!outputDirectory.exists() && !outputDirectory.mkdirs()) {
            throw new MojoExecutionException("Cannot create output directory: " + outputDirectory);
        }

        Path dumpPath = outputDirectory.toPath().resolve(outputFile);

        getLog().info("Starting mini Spring context to execute dump...");

        PostgreSQLProperties props = getProperties(dumpPath);

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(DumperAutoConfiguration.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .initializers(applicationContext -> {
                    applicationContext.getBeanFactory().registerSingleton("postgresProperties", props);
                })
                .run()) {

            PostgreSQLDumpService postgreSQLDumpService = ctx.getBean(PostgreSQLDumpService.class);
            CommandService.CommandResult result = postgreSQLDumpService.execute();

            if (result.timedOut()) {
                throw new MojoExecutionException("Dump command timed out.");
            }

            if (result.exitCode() != 0) {
                throw new MojoExecutionException("Dump command failed with exit code " + result.exitCode() + ": " + result.stderr());
            }

            if (!Files.exists(dumpPath)) {
                throw new MojoExecutionException("Dump file was not created at: " + dumpPath);
            }

            getLog().info("Dump generated successfully: " + dumpPath);

        } catch (MojoExecutionException e) {
            throw e;
        } catch (IOException e) {
            throw new MojoExecutionException("Failed to execute dump command", e);
        } catch (Exception e) {
            throw new MojoExecutionException("Failed to start Spring context or execute dump", e);
        }
    }

    private @NonNull PostgreSQLProperties getProperties(Path dumpPath) {
        PostgreSQLProperties props = new PostgreSQLProperties();
        props.setHost(host);
        props.setPort(port);
        props.setUsername(username);
        props.setPassword(password);
        props.setOutputFile(dumpPath.toAbsolutePath().toString());
        props.setGlobalsOnly(globalsOnly);
        props.setRolesOnly(rolesOnly);
        props.setTablespacesOnly(tablespacesOnly);
        props.setNoPrivileges(noPrivileges);
        props.setNoOwner(noOwner);
        props.setClean(clean);
        props.setIfExists(ifExists);
        props.setInserts(inserts);
        return props;
    }
}
