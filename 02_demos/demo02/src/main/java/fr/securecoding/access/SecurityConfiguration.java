package fr.securecoding.access;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Value("${access.strict:true}") boolean strict) throws Exception {
        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers("/", "/login", "/error", "/favicon.ico").permitAll();
            // Une authentification seule ne suffit pas pour autoriser une fonction administrative.
            if (strict) {
                auth.requestMatchers("/admin").hasRole("ADMIN");
            } else {
                auth.requestMatchers("/admin").authenticated();
            }
            auth.requestMatchers("/documents/*").authenticated();
            auth.anyRequest().denyAll();
        });
        http.formLogin(form -> form.defaultSuccessUrl("/", true).permitAll());
        http.logout(logout -> logout.logoutSuccessUrl("/?logout").invalidateHttpSession(true));
        http.sessionManagement(session -> {
            // Le renouvellement de l'identifiant protège contre la fixation de session.
            if (strict) {
                session.sessionFixation(fixation -> fixation.changeSessionId());
            } else {
                session.sessionFixation(fixation -> fixation.none());
            }
        });
        // La protection CSRF reste active dans les deux configurations.
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("alice").password(encoder.encode("Alice-Local-2026!")).roles("USER").build(),
                User.withUsername("bob").password(encoder.encode("Bob-Local-2026!")).roles("USER").build(),
                User.withUsername("admin").password(encoder.encode("Admin-Local-2026!")).roles("ADMIN").build());
    }
}
