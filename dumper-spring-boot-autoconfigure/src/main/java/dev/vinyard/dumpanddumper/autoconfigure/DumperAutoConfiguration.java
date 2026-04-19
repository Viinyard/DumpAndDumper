package dev.vinyard.dumpanddumper.autoconfigure;

import dev.vinyard.dumpanddumper.core.CommandService;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLService;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/*
 * Auto configuration for Dump And Dumper
 */
@AutoConfiguration
@EnableConfigurationProperties(PostgreSQLProperties.class)
public class DumperAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CommandService commandService() {
        return new CommandService();
    }

    @Bean
    @ConditionalOnMissingBean
    public PostgreSQLService postgreSQLService(CommandService commandService, PostgreSQLProperties postgreSQLProperties) {
        return new PostgreSQLService(commandService, postgreSQLProperties);
    }
}
