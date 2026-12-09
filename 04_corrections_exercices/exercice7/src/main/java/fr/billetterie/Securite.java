package fr.billetterie;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class Securite {
    @Bean
    InMemoryUserDetailsManager users() {
        var encodeur = new BCryptPasswordEncoder();
        var builder = User.builder().passwordEncoder(mot -> "{bcrypt}" + encodeur.encode(mot));
        return new InMemoryUserDetailsManager(builder.username("alice").password("alice-local").roles("CLIENT").build(), builder.username("bob").password("bob-local").roles("CLIENT").build(), builder.username("clara").password("clara-local").roles("AGENT").build(), builder.username("david").password("david-local").roles("AGENT").build(), builder.username("admin").password("admin-local").roles("ADMIN").build());
    }

    @Bean
    SecurityFilterChain access(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth.requestMatchers("/actuator/health").permitAll()
                // Q7 — Les informations de supervision sont réservées à l’administration.
                .requestMatchers("/actuator/info").hasRole("ADMIN").requestMatchers("/api/remboursements/**").hasRole("AGENT").requestMatchers("/api/achats").hasRole("CLIENT").requestMatchers("/", "/index.html", "/style.css", "/app.js", "/api/**").authenticated().requestMatchers("/error").permitAll().anyRequest().denyAll()).formLogin(form -> form.defaultSuccessUrl("/", true)).httpBasic(withDefaults()).build();
    }
}
