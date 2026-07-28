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
     * PostgreSQL database to connect to.
     */
    private String database = "postgres";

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

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(String outputFile) {
        this.outputFile = outputFile;
    }

    public String getInputFile() {
        return inputFile;
    }

    public void setInputFile(String inputFile) {
        this.inputFile = inputFile;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public boolean isGlobalsOnly() {
        return globalsOnly;
    }

    public void setGlobalsOnly(boolean globalsOnly) {
        this.globalsOnly = globalsOnly;
    }

    public boolean isRolesOnly() {
        return rolesOnly;
    }

    public void setRolesOnly(boolean rolesOnly) {
        this.rolesOnly = rolesOnly;
    }

    public boolean isTablespacesOnly() {
        return tablespacesOnly;
    }

    public void setTablespacesOnly(boolean tablespacesOnly) {
        this.tablespacesOnly = tablespacesOnly;
    }

    public boolean isNoPrivileges() {
        return noPrivileges;
    }

    public void setNoPrivileges(boolean noPrivileges) {
        this.noPrivileges = noPrivileges;
    }

    public boolean isNoOwner() {
        return noOwner;
    }

    public void setNoOwner(boolean noOwner) {
        this.noOwner = noOwner;
    }

    public boolean isClean() {
        return clean;
    }

    public void setClean(boolean clean) {
        this.clean = clean;
    }

    public boolean isIfExists() {
        return ifExists;
    }

    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    public boolean isInserts() {
        return inserts;
    }

    public void setInserts(boolean inserts) {
        this.inserts = inserts;
    }

    public String[] getExtraArgs() {
        return extraArgs;
    }

    public void setExtraArgs(String[] extraArgs) {
        this.extraArgs = extraArgs;
    }
}
