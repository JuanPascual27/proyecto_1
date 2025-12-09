package com.ingsoft.sentinel_map.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

import com.ingsoft.sentinel_map.security.CustomUserDetailsService;
import com.ingsoft.sentinel_map.security.JwtAuthFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	@Autowired
	private JwtAuthFilter jwtAuthFilter;
	@Autowired
    private CustomUserDetailsService userDetailsService;
	@Autowired
	private CorsConfigurationSource corsConfigurationSource;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    	http
    	.csrf(csrf -> csrf.disable())
    	.cors(cors -> cors.configurationSource(corsConfigurationSource))
    	.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    	.authorizeHttpRequests(auth -> auth
    			// public
    			.requestMatchers("/auth/**", "/risk/**").permitAll()
    			// private
    			.requestMatchers("/risk/submit", "/risks/confirm", "/user/**", "/dataset/**").authenticated()
    			.anyRequest().permitAll()
    			)
    	.userDetailsService(userDetailsService);
    	
    	http.authenticationProvider(daoAuthenticationProvider());
    	http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
    	
    	return http.build();
    }

    @Bean
    AuthenticationProvider daoAuthenticationProvider() {
    	DaoAuthenticationProvider p = new DaoAuthenticationProvider(userDetailsService);
    	p.setPasswordEncoder(passwordEncoder());
    	return p;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration cfg)
            throws Exception {
    	return cfg.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
    	return new BCryptPasswordEncoder();
    }
}
