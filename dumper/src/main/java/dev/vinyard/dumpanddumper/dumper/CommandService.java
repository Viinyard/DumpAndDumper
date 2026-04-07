package dev.vinyard.dumpanddumper.dumper;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteException;
import org.apache.commons.exec.ExecuteWatchdog;
import org.apache.commons.exec.PumpStreamHandler;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

@Slf4j
@Service
public class CommandService {

    public record CommandResult(int exitCode, String stdout, String stderr, boolean timedOut) {}

    public CommandResult run(Duration timeout, String executable, String... args) throws IOException {
        return run(timeout, null, executable, args);
    }

    public CommandResult run(Duration timeout, Map<String, String> environment, String executable, String... args) throws IOException {
        CommandLine cmd = new CommandLine(executable);
        cmd.addArguments(args, false);

        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();
        PumpStreamHandler streamHandler = new PumpStreamHandler(stdout, stderr);

        DefaultExecutor executor = DefaultExecutor.builder().get();
        executor.setStreamHandler(streamHandler);

        ExecuteWatchdog watchdog = ExecuteWatchdog.builder().setTimeout(timeout).get();
        executor.setWatchdog(watchdog);

        int exitCode;
        try {
            exitCode = environment != null ? executor.execute(cmd, environment) : executor.execute(cmd);
        } catch (ExecuteException e) {
            exitCode = e.getExitValue();
        }

        String out = stdout.toString(StandardCharsets.UTF_8);
        String err = stderr.toString(StandardCharsets.UTF_8);
        
        boolean timedOut = watchdog.killedProcess();

        return new CommandResult(exitCode, out, err, timedOut);
    }
}
