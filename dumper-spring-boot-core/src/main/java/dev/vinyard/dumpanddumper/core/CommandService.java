package dev.vinyard.dumpanddumper.core;

import org.apache.commons.exec.*;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/**
 * Low-level service that spawns an external process and captures its output.
 *
 * <p>{@code CommandService} wraps Apache Commons Exec to provide a simple,
 * synchronous API for running command-line tools. It captures both
 * {@code stdout} and {@code stderr} as UTF-8 strings and reports whether
 * the process was killed due to a timeout.</p>
 *
 * @author vinyard
 * @see DumpService
 */
public class CommandService {

    /**
     * Immutable result of a command execution.
     *
     * @param exitCode the process exit code ({@code 0} typically indicates success)
     * @param stdout   the captured standard output as a UTF-8 string
     * @param stderr   the captured standard error as a UTF-8 string
     * @param timedOut {@code true} if the process was killed because it exceeded the configured timeout
     */
    public record CommandResult(int exitCode, String stdout, String stderr, boolean timedOut) {}

    /**
     * Runs an external command with the given timeout and no custom environment.
     *
     * <p>This is a convenience overload that delegates to
     * {@link #run(Duration, Map, String, String...)} with a {@code null}
     * environment map, inheriting the current process environment.</p>
     *
     * @param timeout    the maximum duration to wait before killing the process
     * @param executable the command to execute
     * @param args       the command-line arguments
     * @return the result of the execution
     * @throws IOException if the process cannot be started
     */
    public CommandResult run(Duration timeout, String executable, String... args) throws IOException {
        return run(timeout, null, executable, args);
    }

    /**
     * Runs an external command with the given timeout and custom environment variables.
     *
     * <p>The process is monitored by a {@link ExecuteWatchdog}; if the
     * configured {@code timeout} elapses the process is destroyed and
     * {@link CommandResult#timedOut()} will return {@code true}.</p>
     *
     * @param timeout     the maximum duration to wait before killing the process
     * @param environment an optional map of environment variables (may be {@code null}
     *                    to inherit the current process environment)
     * @param executable  the command to execute
     * @param args        the command-line arguments
     * @return the result of the execution including exit code, output streams and timeout flag
     * @throws IOException if the process cannot be started
     */
    public CommandResult run(Duration timeout, @Nullable Map<String, String> environment, @NonNull String executable, String... args) throws IOException {
        CommandLine cmd = new CommandLine(executable);
        cmd.addArguments(args, false);

        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();
        PumpStreamHandler streamHandler = new PumpStreamHandler(stdout, stderr);

        DefaultExecutor executor = DefaultExecutor.builder().get();
        executor.setStreamHandler(streamHandler);

        Optional<ExecuteWatchdog> executeWatchdog = Optional.ofNullable(timeout)
                .map(ExecuteWatchdog.builder()::setTimeout)
                .map(ExecuteWatchdog.Builder::get);
        
        executeWatchdog.ifPresent(executor::setWatchdog);

        int exitCode;
        try {
            exitCode = environment != null ? executor.execute(cmd, environment) : executor.execute(cmd);
        } catch (ExecuteException e) {
            exitCode = e.getExitValue();
        }

        String out = stdout.toString(StandardCharsets.UTF_8);
        String err = stderr.toString(StandardCharsets.UTF_8);
        
        boolean timedOut = executeWatchdog.map(ExecuteWatchdog::killedProcess).orElse(false);

        return new CommandResult(exitCode, out, err, timedOut);
    }
}
