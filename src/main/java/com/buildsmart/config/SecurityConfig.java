package com.buildsmart.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.buildsmart.entity.User;
import com.buildsmart.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;

@EnableWebSecurity
@Configuration
public class SecurityConfig {
    
    @Autowired
    private UserRepository userRepository;
    
    @Bean
    public PasswordEncoder passwordEncoder() { 
        return new CustomPasswordEncoder(); 
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
            
            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUsername())
                    .password(user.getPassword())
                    .roles(user.getRole().getName().replace("ROLE_", ""))
                    .disabled(!user.isActive())
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/static/**", "/", "/login.html", "/*.html", "/uploads/**").permitAll()
                        .requestMatchers("/api/user/profile/**").authenticated()
                        .requestMatchers("/admin.html", "/admin/**", "/user-management.html", "/api/users/**").hasAnyRole("ADMIN", "IT")
                        .requestMatchers("/finance.html", "/api/finance/**").hasAnyRole("FINANCE", "IT", "ADMIN")
                        .requestMatchers("/projects.html", "/api/projects/**").hasAnyRole("PM", "IT")
                        .requestMatchers("/employees.html", "/api/employees/**").hasAnyRole("HR", "IT")
                        .requestMatchers("/site-manager.html", "/api/site/**").hasAnyRole("SITE", "IT")
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()))
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/login.html?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login.html?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .httpBasic(httpBasic -> {});
        return http.build();
    }
}
