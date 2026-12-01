package in.johnrafaellim.expensetrackerapi.config;

import in.johnrafaellim.expensetrackerapi.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

//    @Autowired
//    private CustomUserDetailsService customUserDetailsService;

    // Replaces configure(HttpSecurity http)
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register").permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    // Replaces NoOpPasswordEncoder.getInstance()
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Replaces configure(AuthenticationManagerBuilder auth) with inMemoryAuthentication()
    //    @Bean
    //    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
    //        UserDetails raffy = User.withUsername("raffy")
    //                .password(encoder.encode("12345"))
    //                .authorities("admin")
    //                .build();
    //
    //        UserDetails rafuser = User.withUsername("rafuser")
    //                .password(encoder.encode("12345"))
    //                .authorities("user")
    //                .build();

    //        return new InMemoryUserDetailsManager(customUserDetailsService);
    //    }

    // Replaces authenticationManagerBean(); only needed if you inject AuthenticationManager elsewhere
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}