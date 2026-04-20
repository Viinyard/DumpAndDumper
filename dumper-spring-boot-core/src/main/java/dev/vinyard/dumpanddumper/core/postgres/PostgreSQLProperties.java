package dev.vinyard.dumpanddumper.core.postgres;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuration properties for the PostgreSQL {@code pg_dumpall} and {@code psql} commands.
 *
 * <p>Each property maps to a {@code pg_dumpall} / {@code psql} command-line option or
 * environment variable. Sensible defaults are provided so that only the
 * properties relevant to a specific deployment need to be overridden.</p>
 *
 * @author vinyard
 * @see PostgreSQLDumpService
 * @see PostgreSQLRestoreService
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "dumper.postgres")
public class PostgreSQLProperties {

    /**
     * PostgreSQL server host.
     */
    private String host = "localhost";

    /**
     * PostgreSQL server port.
     */
    private int port = 5432;

    /**
     * PostgreSQL username.
     */
    private String username = "postgres";

    /**
     * PostgreSQL password (passed via PGPASSWORD environment variable).
     */
    private String password = "postgres";

    /**
     * Output file path for the dump.
     */
    private String outputFile = "dump.bak";

    /**
     * Input file path for the restore (used by {@code psql --file}).
     */
    private String inputFile = "dump.bak";

    /**
     * Maximum duration before the command is killed.
     */
    private Duration timeout;

    /**
     * Dump only global objects (roles and tablespaces), no databases.
     */
    private boolean globalsOnly = false;

    /**
     * Dump only roles, no databases or tablespaces.
     */
    private boolean rolesOnly = false;

    /**
     * Dump only tablespaces, no databases or roles.
     */
    private boolean tablespacesOnly = false;

    /**
     * Do not dump privileges (GRANT/REVOKE).
     */
    private boolean noPrivileges = false;

    /**
     * Do not dump ownership (ALTER OWNER).
     */
    private boolean noOwner = false;

    /**
     * Issue DROP commands before CREATE commands.
     */
    private boolean clean = false;

    /**
     * Use IF EXISTS when dropping objects.
     */
    private boolean ifExists = false;

    /**
     * Dump data as INSERT commands rather than COPY.
     */
    private boolean inserts = false;

    /**
     * Additional raw arguments to pass to pg_dumpall.
     */
    private String[] extraArgs = {};
}

