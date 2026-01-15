package com.manh.config;

import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTParser;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

//@Configuration
//@EnableWebSecurity
public class SecurityConfigCommented {

        Logger logger  = LoggerFactory.getLogger("SecurityConfig");

//        @Value("${spring.security.oauth2.provider.enabled:true}")
//        private boolean securityEnabled;


//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//
//        http
//                .authorizeHttpRequests(authorize -> authorize
//                        .requestMatchers("/login/**", "/actuator/**").permitAll()
//                        .anyRequest().authenticated()
//                )
//                .oauth2Login(withDefaults()) // OAuth2 Client behavior
//                .oauth2ResourceServer(oauth2 -> oauth2
//                        .authenticationManagerResolver(customAuthenticationManagerResolver()) // Custom logic for multi-realm
//                );
//
//        return http.build();
//    }

    /**
     * Configures the security filter chain for OAuth2 Login, OAuth2 Client, and JWT resource server.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        if (!securityEnabled) {
//            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
//            return http.build();
//        }
        http
                .csrf().disable()
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/login/**", "/actuator/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(withDefaults())       // Enables OAuth2 login (authorization_code flow)
                .oauth2Client(withDefaults())      // Enables OAuth2 client context (required for TokenRelay)
                .logout(logout -> logout
                        .logoutSuccessUrl("/")  // or redirect to IdP logout endpoint if needed
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.authenticationManagerResolver(customAuthenticationManagerResolver()) // Multi-realm support
                );

        return http.build();
    }

    @Bean
//    @ConditionalOnProperty(name = "spring.security.oauth2.provider.enabled", havingValue = "true", matchIfMissing = true)
    public AuthenticationManagerResolver<HttpServletRequest> customAuthenticationManagerResolver() {
//        JwtDecoder jwtDecoderRealmA = JwtDecoders.fromIssuerLocation("http://0.0.0.0:8080/realms/multitannt-realm-1");
//        JwtDecoder jwtDecoderRealmB = JwtDecoders.fromIssuerLocation("http://0.0.0.0:8080/realms/multitannt-realm-2");

        JwtDecoder jwtDecoderRealmA = JwtDecoders.fromIssuerLocation("http://0.0.0.0:8080/realms/multitannt-realm-1");
        JwtDecoder jwtDecoderRealmB = JwtDecoders.fromIssuerLocation("http://0.0.0.0:8080/realms/multitannt-realm-2");

        JwtAuthenticationProvider providerA = new JwtAuthenticationProvider(jwtDecoderRealmA);
        JwtAuthenticationProvider providerB = new JwtAuthenticationProvider(jwtDecoderRealmB);

        return request -> {
            String token = resolveToken(request);
            if (token != null) {
                try {
                    JWT jwt = JWTParser.parse(token);
                    String issuer = jwt.getJWTClaimsSet().getIssuer();
                    logger.info("Realm Issuer :"+ issuer);

                    if ("http://0.0.0.0:8080/realms/multitannt-realm-1".equals(issuer)) {
                        logger.info("Realm 1");
                        return authentication -> providerA.authenticate(authentication);
                    } else if ("http://0.0.0.0:8080/realms/multitannt-realm-2".equals(issuer)) {
                        logger.info("Realm 2");

                        return authentication -> providerB.authenticate(authentication);
                    }
                } catch (Exception ex) {
                    throw new BadCredentialsException("Invalid token", ex);
                }
            }
            throw new AuthenticationCredentialsNotFoundException("No JWT token found in request");
        };
    }

    private String resolveToken(HttpServletRequest request) {
        String bearer = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (bearer != null && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        return null;
    }

//    @Bean
//    public FilterRegistrationBean<TokenRelayMvcFilter> tokenRelayMvcFilter(TokenRelayMvcFilter filter) {
//        FilterRegistrationBean<TokenRelayMvcFilter> registration = new FilterRegistrationBean<>();
//        registration.setFilter(filter);
//        registration.setOrder(1); // Ensure it runs before other filters if needed
//        return registration;
//    }




}

