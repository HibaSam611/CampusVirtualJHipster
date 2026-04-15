package com.app.campusvirtual.config;

import static org.springframework.security.config.Customizer.withDefaults;

import com.app.campusvirtual.security.*;
import com.app.campusvirtual.web.filter.SpaWebFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import tech.jhipster.config.JHipsterProperties;

@Configuration
@EnableMethodSecurity(securedEnabled = true) //activa el procesamiento de anotaciones de seguridad en toda la app
public class SecurityConfiguration {

    private final JHipsterProperties jHipsterProperties;

    public SecurityConfiguration(JHipsterProperties jHipsterProperties) {
        this.jHipsterProperties = jHipsterProperties;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http
            .cors(withDefaults())
            .csrf(csrf -> csrf.disable())
            .addFilterAfter(new SpaWebFilter(), BasicAuthenticationFilter.class)
            .headers(headers ->
                headers
                    .contentSecurityPolicy(csp -> csp.policyDirectives(jHipsterProperties.getSecurity().getContentSecurityPolicy()))
                    .frameOptions(FrameOptionsConfig::sameOrigin)
                    .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                    .permissionsPolicyHeader(permissions ->
                        permissions.policy(
                            "camera=(), fullscreen=(self), geolocation=(), gyroscope=(), magnetometer=(), microphone=(), midi=(), payment=(), sync-xhr=()"
                        )
                    )
            )
            .authorizeHttpRequests(authz ->
                authz
                    // 1. RECURSOS PÚBLICOS Y ESTÁTICOS (Siempre primero)
                    .requestMatchers("/index.html", "/*.js", "/*.txt", "/*.json", "/*.map", "/*.css")
                    .permitAll()
                    .requestMatchers("/*.ico", "/*.png", "/*.svg", "/*.webapp")
                    .permitAll()
                    .requestMatchers("/content/**")
                    .permitAll()
                    .requestMatchers("/resources/**")
                    .permitAll()
                    // --- REGLAS CRÍTICAS PARA LAS FOTOS DE PERFIL (Mover aquí arriba) ---
                    .requestMatchers(HttpMethod.GET, "/api/content/fotos-perfil/**")
                    .permitAll()
                    .requestMatchers("/api/account/upload-avatar")
                    .authenticated()
                    // -----------------------------------------------------------------
                    // --- REGLA PARA LAS PORTADAS DE LOS CURSOS ---
                    // Las etiquetas <img> del navegador no envían el token JWT, así que
                    // el GET de la imagen debe ser público (igual que las fotos de perfil).
                    // La subida (POST upload-imagen) sí está protegida en el propio CursoResource
                    // con @PreAuthorize.
                    .requestMatchers(HttpMethod.GET, "/api/content/cursos/**")
                    .permitAll()
                    // -----------------------------------------------------------------

                    .requestMatchers("/swagger-ui/**")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/authenticate")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/authenticate")
                    .permitAll()
                    .requestMatchers("/api/register")
                    .permitAll()
                    .requestMatchers("/api/activate")
                    .permitAll()
                    .requestMatchers("/api/account/reset-password/init")
                    .permitAll()
                    .requestMatchers("/api/account/reset-password/finish")
                    .permitAll()
                    .requestMatchers("/management/health")
                    .permitAll()
                    .requestMatchers("/management/health/**")
                    .permitAll()
                    .requestMatchers("/management/info")
                    .permitAll()
                    .requestMatchers("/management/prometheus")
                    .permitAll()
                    // 2. REGLAS DE ADMINISTRACIÓN
                    .requestMatchers("/api/admin/**")
                    .hasAuthority(AuthoritiesConstants.ADMIN)
                    .requestMatchers("/management/**")
                    .hasAuthority(AuthoritiesConstants.ADMIN)
                    .requestMatchers("/v3/api-docs/**")
                    .hasAuthority(AuthoritiesConstants.ADMIN)
                    // 3. REGLAS DE ENTREGAS Y CURSOS
                    .requestMatchers(HttpMethod.POST, "/api/entregas/upload")
                    .authenticated()
                    .requestMatchers(HttpMethod.GET, "/api/entregas/download/**")
                    .authenticated()
                    .requestMatchers("/api/cursos/disponibles")
                    .authenticated()
                    .requestMatchers("/api/cursos/**")
                    .authenticated()
                    // 4. REGLA GENERAL PARA API (Siempre al final de las reglas /api/)
                    .requestMatchers("/api/**")
                    .authenticated()
                    .requestMatchers("/websocket/**")
                    .authenticated()
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions ->
                exceptions
                    .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint())
                    .accessDeniedHandler(new BearerTokenAccessDeniedHandler())
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(withDefaults()));
        return http.build();
    }
}
