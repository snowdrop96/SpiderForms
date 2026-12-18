package com.spiderforms.config;

import com.spiderforms.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationProvider authenticationProvider,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {

        http
                .cors(Customizer.withDefaults())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authenticationProvider(authenticationProvider)
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login").permitAll()


                        .requestMatchers(HttpMethod.GET,
                                "/api/admin/offices",
                                "/api/admin/departments",
                                "/api/admin/departments-by-course",
                                "/api/admin/student-years",
                                "/api/admin/student-courses")
                        .hasAnyRole("OFFICE", "ADMIN")


                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/forms/available")
                                .hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/forms/*/fields")
                                .authenticated()
                        .requestMatchers(HttpMethod.POST,
                                "/api/forms",
                                "/api/forms/*/fields").hasRole("OFFICE")
                        .requestMatchers("/api/forms/**").hasAnyRole("OFFICE", "ADMIN")

                        .requestMatchers(
                                "/api/submissions/office",
                                "/api/submissions/office/**").hasRole("OFFICE")
                        .requestMatchers(HttpMethod.PATCH, "/api/submissions/*/status")
                                .hasRole("OFFICE")
                        .requestMatchers(HttpMethod.POST, "/api/submissions").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.POST, "/api/submissions/*/files")
                                .hasRole("STUDENT")
                        .requestMatchers(HttpMethod.PUT, "/api/submissions/*/resubmit").hasRole("STUDENT")
                        .requestMatchers("/api/submissions/student/**").hasRole("STUDENT")
                        .requestMatchers("/api/office/**").hasRole("OFFICE")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form.disable())
                .exceptionHandling(exceptions ->
                        exceptions.authenticationEntryPoint((request, response, exception) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write("""
                                    {
                                        "status": 401,
                                        "error": "Unauthorized",
                                        "message": "Authentication is required"
                                    }
                                    """);
                        })
                                .accessDeniedHandler((request, response, exception) -> {

                                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                    response.setContentType("application/json");
                                    response.setCharacterEncoding("UTF-8");

                                    response.getWriter().write("""
        {
            "status": 403,
            "error": "Forbidden",
            "message": "You do not have permission to access this resource"
        }
        """);
                                })
                )
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }


}
