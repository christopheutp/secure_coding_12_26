package fr.logistique.expedition;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.logging.Logger;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean(destroyMethod = "close")
    Partenaires partenaires() throws java.io.IOException {
        return new Partenaires();
    }

    @Bean
    Registre registre() {
        return new Registre();
    }

    @Bean
    ExpeditionService expeditions(Partenaires p, Registre r) {
        return new ExpeditionService(p, r, Logger.getLogger("fr.logistique.audit"));
    }
}
