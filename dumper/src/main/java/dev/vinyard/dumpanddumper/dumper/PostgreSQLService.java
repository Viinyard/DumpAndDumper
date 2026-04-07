package dev.vinyard.dumpanddumper.dumper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostgreSQLService {

    private final CommandService commandService;
    private final DumperPostgresProperties properties;

    public CommandService.CommandResult dumpAll() throws IOException {
        List<String> args = buildArguments();
        Map<String, String> env = buildEnvironment();

        log.info("Running pg_dumpall with executable: {}", properties.getExecutable());
        log.debug("Arguments: {}", args);

        CommandService.CommandResult result = commandService.run(
                properties.getTimeout(),
                env,
                properties.getExecutable(),
                args.toArray(String[]::new)
        );

        if (result.exitCode() != 0) {
            log.error("pg_dumpall failed with exit code {}. stderr: {}", result.exitCode(), result.stderr());
        } else {
            log.info("pg_dumpall completed successfully.");
        }

        if (result.timedOut()) {
            log.error("pg_dumpall was killed after timeout of {}", properties.getTimeout());
        }

        return result;
    }

    private List<String> buildArguments() {
        List<String> args = new ArrayList<>();

        args.add("--host");
        args.add(properties.getHost());

        args.add("--port");
        args.add(String.valueOf(properties.getPort()));

        if (properties.getUsername() != null && !properties.getUsername().isBlank()) {
            args.add("--username");
            args.add(properties.getUsername());
        }

        // Disable interactive password prompt (use PGPASSWORD env var instead)
        args.add("--no-password");

        if (properties.getOutputFile() != null && !properties.getOutputFile().isBlank()) {
            args.add("--file");
            args.add(properties.getOutputFile());
        }

        if (properties.isGlobalsOnly()) {
            args.add("--globals-only");
        }

        if (properties.isRolesOnly()) {
            args.add("--roles-only");
        }

        if (properties.isTablespacesOnly()) {
            args.add("--tablespaces-only");
        }

        if (properties.isNoPrivileges()) {
            args.add("--no-privileges");
        }

        if (properties.isNoOwner()) {
            args.add("--no-owner");
        }

        if (properties.isClean()) {
            args.add("--clean");
        }

        if (properties.isIfExists()) {
            args.add("--if-exists");
        }

        if (properties.isInserts()) {
            args.add("--inserts");
        }

        if (properties.getExtraArgs() != null) {
            args.addAll(Arrays.asList(properties.getExtraArgs()));
        }

        return args;
    }

    private Map<String, String> buildEnvironment() {
        Map<String, String> env = new HashMap<>(System.getenv());

        if (properties.getPassword() != null && !properties.getPassword().isBlank()) {
            env.put("PGPASSWORD", properties.getPassword());
        }

        return env;
    }
}
