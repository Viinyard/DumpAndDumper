package dev.vinyard.dumpanddumper.autoconfigure;

import dev.vinyard.dumpanddumper.core.CommandService;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLDumpService;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLProperties;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLRestoreService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/*
 * Autoconfiguration for Dump And Dumper
 */
@AutoConfiguration
public class DumperAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CommandService commandService() {
        return new CommandService();
    }

    @Bean
    @ConditionalOnMissingBean
    public PostgreSQLDumpService postgreSQLDumpService(CommandService commandService, PostgreSQLProperties postgreSQLProperties) {
        return new PostgreSQLDumpService(commandService, postgreSQLProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public PostgreSQLRestoreService postgreSQLRestoreService(CommandService commandService, PostgreSQLProperties postgreSQLProperties) {
        return new PostgreSQLRestoreService(commandService, postgreSQLProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public PostgreSQLProperties postgreSQLProperties() {
        return new PostgreSQLProperties();
    }
}
