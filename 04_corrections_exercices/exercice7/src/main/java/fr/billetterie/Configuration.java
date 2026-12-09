package fr.billetterie;

import javax.sql.DataSource;

import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;

@org.springframework.context.annotation.Configuration
public class Configuration {
    @Bean
    Depot depot(DataSource source) {
        return new DepotJdbc(source);
    }

    @Bean
    Billetterie billetterie(Depot depot) {
        var logger = LoggerFactory.getLogger("audit.billetterie");
        return new Billetterie(depot, message -> logger.info("{}", message));
    }
}
