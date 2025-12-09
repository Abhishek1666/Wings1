package com.example.Problem3.config;


import com.example.Problem3.filter.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import com.example.Problem3.config.UserInforUserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.tags.HtmlEscapeTag;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter authFilter;

    UserDetailsService userDetailsService() {
        return new UserInforUserDetailsService();
    }

    @Bean
    WebSecurityCustomizer webSecurityCustomizer(){

        return (web) -> web.ignoring().requestMatchers("/user/register","/user/login","/h2-console/**");


    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
       http.csrf(customizer->customizer.disable());
       http.authorizeHttpRequests(request->
               request.requestMatchers("/api/public/**").permitAll()
                       .requestMatchers("/api/auth/seller/**").hasAuthority("SELLER")
                       .requestMatchers("/api/auth/consumer/**").hasAuthority("CONSUMER")
                       .anyRequest().authenticated());
       http.sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
       http.addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);
       return http.build();

    }

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

}
