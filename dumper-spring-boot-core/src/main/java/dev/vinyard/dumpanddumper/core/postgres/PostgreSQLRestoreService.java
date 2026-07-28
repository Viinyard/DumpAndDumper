package dev.vinyard.dumpanddumper.core.postgres;

import dev.vinyard.dumpanddumper.core.ArgumentBuilder;
import dev.vinyard.dumpanddumper.core.CommandService;
import dev.vinyard.dumpanddumper.core.DumpService;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.*;

/**
 * {@link DumpService} implementation that invokes the PostgreSQL
 * <a href="https://www.postgresql.org/docs/current/app-psql.html">{@code psql}</a>
 * utility to restore a full cluster dump previously produced by {@code pg_dumpall}.
 *
 * <p>The service translates a {@link PostgreSQLProperties} instance into the
 * corresponding command-line arguments and environment variables expected by
 * {@code psql}. Authentication is handled by injecting the password
 * through the {@code PGPASSWORD} environment variable, and the
 * {@code --no-password} flag is always set to prevent interactive prompts.</p>
 *
 * <h2>Usage example</h2>
 * <pre>{@code
 * CommandService cmd = new CommandService();
 * PostgreSQLProperties props = new PostgreSQLProperties();
 * props.setHost("db.example.com");
 * props.setUsername("admin");
 * props.setPassword("secret");
 * props.setInputFile("/backups/dump.bak");
 *
 * PostgreSQLRestoreService service = new PostgreSQLRestoreService(cmd, props);
 * CommandService.CommandResult result = service.restore();
 * }</pre>
 *
 * @author vinyard
 * @see DumpService
 * @see PostgreSQLProperties
 * @see CommandService
 */
public class PostgreSQLRestoreService extends DumpService {

    private final PostgreSQLProperties properties;

    /**
     * Creates a new {@code PostgreSQLRestoreService}.
     *
     * @param commandService the service used to execute the {@code psql} process
     * @param properties     the PostgreSQL connection and restore configuration properties
     * @throws NullPointerException if {@code commandService} or {@code properties} is {@code null}
     */
    public PostgreSQLRestoreService(CommandService commandService, PostgreSQLProperties properties) {
        super("psql", commandService, Objects.requireNonNull(properties, "properties must not be null").getTimeout());
        this.properties = properties;
    }

    /**
     * Restores the PostgreSQL cluster from the configured dump file.
     *
     * <p>This is a semantic alias for {@link #execute()} that makes the intent
     * clearer when working with a restore service.</p>
     *
     * @return the {@link CommandService.CommandResult} containing exit code,
     *         stdout, stderr, and timeout status
     * @throws IOException if the process cannot be started
     */
    public CommandService.CommandResult restore() throws IOException {
        return execute();
    }

    /**
     * Builds the list of command-line arguments to pass to {@code psql}.
     *
     * <p>Mandatory arguments ({@code --host}, {@code --port}) are always present.
     * Optional arguments ({@code --username}, {@code -d}, {@code --file}) are included only
     * when the corresponding property has a non-blank value. Boolean flags
     * ({@code --single-transaction}, {@code --set ON_ERROR_STOP=on}) are appended
     * conditionally based on their property values. Any additional raw arguments
     * configured via {@link PostgreSQLProperties#getExtraArgs()} are appended at
     * the end.</p>
     *
     * @return an unmodifiable list of arguments in the order expected by {@code psql}
     */
    @Override
    protected List<String> buildArguments() {
        return ArgumentBuilder.of()
                .addMandatory("--host", properties.getHost())
                .addMandatory("--port", String.valueOf(properties.getPort()))
                .addOptional("--username", properties.getUsername())
                .addOptional("-d", properties.getDatabase())
                .addFlag("--no-password")
                .addOptional("--file", properties.getInputFile())
                .addAll(properties.getExtraArgs())
                .toList();
    }

    /**
     * Builds the environment variables map for the {@code psql} process.
     *
     * <p>The returned map inherits all current system environment variables.
     * If a non-blank password is configured in the properties, it is injected
     * as the {@code PGPASSWORD} variable so that {@code psql} can
     * authenticate without an interactive prompt or a {@code .pgpass} file.</p>
     *
     * @return a mutable map of environment variables to pass to the process
     */
    @Override
    protected Map<String, String> buildEnvironment() {
        Map<String, String> env = new HashMap<>(System.getenv());

        Optional.ofNullable(properties.getPassword())
                .filter(StringUtils::isNotBlank)
                .ifPresent(pw -> env.put("PGPASSWORD", pw));

        return env;
    }
}
