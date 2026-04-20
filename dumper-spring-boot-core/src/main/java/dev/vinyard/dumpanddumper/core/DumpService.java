package dev.vinyard.dumpanddumper.core;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Abstract base class for database dump services.
 *
 * <p>A {@code DumpService} orchestrates the execution of an external dump
 * executable (e.g. {@code pg_dumpall}, {@code mysqldump}) by delegating the
 * actual process management to a {@link CommandService}. Subclasses must
 * provide the command-line arguments and environment variables specific to
 * the target database system.</p>
 *
 * <p>The {@link #execute()} template method follows the
 * <em>Template Method</em> pattern: it calls {@link #buildArguments()} and
 * {@link #buildEnvironment()}, runs the executable, and logs the outcome.</p>
 *
 * @author vinyard
 * @see CommandService
 */
@Slf4j
public abstract class DumpService {

    private final String executable;
    private final CommandService commandService;
    private final Duration timeout;

    /**
     * Creates a new {@code DumpService} with an explicit timeout.
     *
     * @param executable     the path or name of the dump executable (e.g. {@code "pg_dumpall"})
     * @param commandService the service used to spawn and manage the external process
     * @param timeout        the maximum duration to wait before killing the process,
     *                       or {@code null} for no timeout
     */
    public DumpService(String executable, CommandService commandService, Duration timeout) {
        this.executable = executable;
        this.commandService = commandService;
        this.timeout = timeout;
    }

    /**
     * Creates a new {@code DumpService} with no timeout.
     *
     * @param executable     the path or name of the dump executable
     * @param commandService the service used to spawn and manage the external process
     */
    public DumpService(String executable, CommandService commandService) {
        this(executable, commandService, null);
    }

    /**
     * Executes the dump command and returns the result.
     *
     * <p>This method builds the argument list and environment map via the
     * abstract hooks {@link #buildArguments()} and {@link #buildEnvironment()},
     * then delegates to {@link CommandService#run}. The outcome is logged at
     * the appropriate level (info on success, error on failure or timeout).</p>
     *
     * @return the {@link CommandService.CommandResult} containing exit code,
     * stdout, stderr, and timeout status
     * @throws IOException if the process cannot be started
     */
    public CommandService.CommandResult execute() throws IOException {
        List<String> args = buildArguments();
        Map<String, String> env = buildEnvironment();

        log.info("Running {} with arguments : {}", executable, args);

        CommandService.CommandResult result = commandService.run(
                timeout,
                env,
                executable,
                args.toArray(String[]::new)
        );

        if (result.exitCode() != 0) {
            log.error("{} failed with exit code {}. stderr: {}", executable, result.exitCode(), result.stderr());
        } else {
            log.info("{} completed successfully.", executable);
        }

        if (result.timedOut()) {
            log.error("{} was killed after timeout of {}", executable, timeout);
        }

        if (!result.stderr().isBlank()) {
            log.info("{} stderr:\n{}", executable, result.stderr());
        }

        return result;
    }

    /**
     * Builds the list of command-line arguments to pass to the executable.
     *
     * <p>Implementations should use {@link ArgumentBuilder} or construct the
     * list directly. The returned list must not include the executable name
     * itself.</p>
     *
     * @return an ordered list of arguments
     */
    protected abstract List<String> buildArguments();

    /**
     * Builds the environment variables map for the external process.
     *
     * <p>Implementations typically start from {@link System#getenv()} and add
     * or override entries (e.g. {@code PGPASSWORD}).</p>
     *
     * @return a map of environment variable names to values
     */
    protected abstract Map<String, String> buildEnvironment();
}
