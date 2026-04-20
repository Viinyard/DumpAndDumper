package dev.vinyard.dumpanddumper.core.postgres;

import dev.vinyard.dumpanddumper.core.ArgumentBuilder;
import dev.vinyard.dumpanddumper.core.CommandService;
import dev.vinyard.dumpanddumper.core.DumpService;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.*;

/**
 * {@link DumpService} implementation that invokes the PostgreSQL
 * <a href="https://www.postgresql.org/docs/current/app-pg-dumpall.html">{@code pg_dumpall}</a>
 * utility to produce a full cluster dump.
 *
 * <p>The service translates a {@link PostgreSQLProperties} instance into the
 * corresponding command-line arguments and environment variables expected by
 * {@code pg_dumpall}. Authentication is handled by injecting the password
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
 *
 * PostgreSQLService service = new PostgreSQLService(cmd, props);
 * CommandService.CommandResult result = service.execute();
 * }</pre>
 *
 * @author vinyard
 * @see DumpService
 * @see PostgreSQLProperties
 * @see CommandService
 */
public class PostgreSQLDumpService extends DumpService {

    private final PostgreSQLProperties properties;

    /**
     * Creates a new {@code PostgreSQLService}.
     *
     * @param commandService the service used to execute the {@code pg_dumpall} process
     * @param properties     the PostgreSQL connection and dump configuration properties
     * @throws NullPointerException if {@code commandService} or {@code properties} is {@code null}
     */
    public PostgreSQLDumpService(CommandService commandService, PostgreSQLProperties properties) {
        super("pg_dumpall", commandService, Objects.requireNonNull(properties, "properties must not be null").getTimeout());
        this.properties = properties;
    }

    /**
     * Dump the PostgreSQL cluster.
     *
     * <p>This is a semantic alias for {@link #execute()} that makes the intent
     * clearer when working with a dump service.</p>
     *
     * @return the {@link CommandService.CommandResult} containing exit code,
     *         stdout, stderr, and timeout status
     * @throws IOException if the process cannot be started
     */
    public CommandService.CommandResult dump() throws IOException {
        return execute();
    }

    /**
     * Builds the list of command-line arguments to pass to {@code pg_dumpall}.
     *
     * <p>Mandatory arguments ({@code --host}, {@code --port}) are always present.
     * Optional arguments ({@code --username}, {@code --file}) are included only
     * when the corresponding property has a non-blank value. Boolean flags
     * ({@code --globals-only}, {@code --clean}, etc.) are appended conditionally
     * based on their property values. Any additional raw arguments configured via
     * {@link PostgreSQLProperties#getExtraArgs()} are appended at the end.</p>
     *
     * @return an unmodifiable list of arguments in the order expected by {@code pg_dumpall}
     */
    @Override
    protected List<String> buildArguments() {
        return ArgumentBuilder.of()
                .addMandatory("--host", properties.getHost())
                .addMandatory("--port", String.valueOf(properties.getPort()))
                .addOptional("--username", properties.getUsername())
                .addFlag("--no-password")
                .addOptional("--file", properties.getOutputFile())
                .addFlagIf(properties.isGlobalsOnly(), "--globals-only")
                .addFlagIf(properties.isRolesOnly(), "--roles-only")
                .addFlagIf(properties.isTablespacesOnly(), "--tablespaces-only")
                .addFlagIf(properties.isNoPrivileges(), "--no-privileges")
                .addFlagIf(properties.isNoOwner(), "--no-owner")
                .addFlagIf(properties.isClean(), "--clean")
                .addFlagIf(properties.isIfExists(), "--if-exists")
                .addFlagIf(properties.isInserts(), "--inserts")
                .addAll(properties.getExtraArgs())
                .toList();
    }

    /**
     * Builds the environment variables map for the {@code pg_dumpall} process.
     *
     * <p>The returned map inherits all current system environment variables.
     * If a non-blank password is configured in the properties, it is injected
     * as the {@code PGPASSWORD} variable so that {@code pg_dumpall} can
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
