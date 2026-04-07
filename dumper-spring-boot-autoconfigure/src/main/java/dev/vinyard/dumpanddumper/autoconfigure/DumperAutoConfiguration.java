package dev.vinyard.dumpanddumper.autoconfigure;

import dev.vinyard.dumpanddumper.core.CommandService;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLService;
import dev.vinyard.dumpanddumper.core.postgres.PostgreSQLProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/*
 * Auto configuration for Dump And Dumper
 */
@AutoConfiguration
public class DumperAutoConfiguration {
    
    @Bean
    public CommandService commandService() {
        return new CommandService();
    }
    
    @Bean
    @ConditionalOnMissingBean(PostgreSQLProperties.class)
    public PostgreSQLProperties postgresProperties() {
        return new PostgreSQLProperties();
    }
    
    @Bean
    public PostgreSQLService postgreSQLService(CommandService commandService, PostgreSQLProperties postgreSQLProperties) {
        return new PostgreSQLService(commandService, postgreSQLProperties);
    }
}
