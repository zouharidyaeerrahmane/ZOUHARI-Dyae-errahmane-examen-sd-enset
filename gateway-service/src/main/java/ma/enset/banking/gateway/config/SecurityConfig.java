package ma.enset.banking.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Configuration de securite de la passerelle.
 *
 * <p>Deux profils :</p>
 * <ul>
 *   <li><b>defaut</b> : chaine permissive pour le POC et les tests locaux ;</li>
 *   <li><b>secure</b> : validation JWT + controle d'acces par scopes OAuth2. Le jeton est
 *       emis par Keycloak ; les autorites sont derivees du claim {@code scope}
 *       (par exemple {@code SCOPE_beneficiaries:read}).</li>
 * </ul>
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    @Profile("!secure")
    public SecurityWebFilterChain developmentSecurityChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges.anyExchange().permitAll())
                .build();
    }

    @Bean
    @Profile("secure")
    public SecurityWebFilterChain securedSecurityChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers("/actuator/health", "/actuator/info").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/beneficiaries/**")
                            .hasAuthority("SCOPE_beneficiaries:read")
                        .pathMatchers("/api/beneficiaries/**")
                            .hasAuthority("SCOPE_beneficiaries:write")
                        .pathMatchers(HttpMethod.GET, "/api/transfers/**")
                            .hasAuthority("SCOPE_transfers:read")
                        .pathMatchers("/api/transfers/**")
                            .hasAuthority("SCOPE_transfers:write")
                        .pathMatchers("/api/chat/**")
                            .hasAuthority("SCOPE_chat:use")
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
}
