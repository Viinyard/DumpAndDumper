package dev.vinyard.dumpanddumper.dumper;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "dumper.postgres")
public class DumperPostgresProperties {

    /**
     * Path to the pg_dumpall executable.
     */
    private String executable = "pg_dumpall";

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
    private String username;

    /**
     * PostgreSQL password (passed via PGPASSWORD environment variable).
     */
    private String password;

    /**
     * Output file path for the dump.
     */
    private String outputFile;

    /**
     * Maximum duration before the command is killed.
     */
    private Duration timeout = Duration.ofHours(1);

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

