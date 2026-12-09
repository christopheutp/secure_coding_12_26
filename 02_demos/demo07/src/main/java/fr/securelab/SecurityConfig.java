package fr.securelab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {
    @Bean
    InMemoryUserDetailsManager users() {
        // Comptes fictifs réservés au serveur local.
        return new InMemoryUserDetailsManager(User.withUsername("alice").password("{noop}alice-local").roles("USER").build(), User.withUsername("bob").password("{noop}bob-local").roles("USER").build(), User.withUsername("admin").password("{noop}admin-local").roles("ADMIN").build());
    }

    @Bean
    SecurityFilterChain access(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                        // Version corrigée : seules les personnes habilitées lisent ces informations.
                        .requestMatchers("/actuator/secureinfo").hasRole("ADMIN")
                        // Version vulnérable : les informations internes sont publiques.
                        .requestMatchers("/actuator/info", "/actuator/health").permitAll().requestMatchers("/api/idor/**").authenticated().requestMatchers("/", "/index.html", "/style.css", "/app.js", "/error", "/api/mass/**", "/api/design/**").permitAll().anyRequest().denyAll())
                // Les comparaisons utilisent uniquement des données éphémères, sans session ni modification persistante.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/mass/**", "/api/design/**")).sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).requestCache(cache -> cache.disable()).httpBasic(withDefaults()).build();
    }
}
