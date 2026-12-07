package com.incondo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    public static final String[] PUBLIC_URLS = {
        "/login", "/acceso_denegado", "/error", "/css/**", "/js/**", "/img/**", "/fav/**", "/webjars/**"
    };

    public static final String[] ADMIN_URLS = {
        "/persona/**", "/filial/**", "/empleado/**", "/alquiler/**", "/parqueo/**", "/area/**", "/visita/historial", "/usuario/**", "/mantenimiento/listado", "/mantenimiento/actualizar", "/dashboard"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityContextRepository securityContextRepository) throws Exception {
        http.securityContext(context -> context.securityContextRepository(securityContextRepository));
        http.authorizeHttpRequests(requests -> requests
                .requestMatchers(PUBLIC_URLS).permitAll()
                .requestMatchers("/super-admin", "/super-admin/**").hasRole("SuperAdmin")
                .requestMatchers("/seleccionar-condominio").hasRole("Seleccion")
                .requestMatchers(ADMIN_URLS).hasRole("Administrador")
                .requestMatchers("/visita/**", "/nota/guardar").hasRole("Guarda")
                .requestMatchers("/nota/**").hasAnyRole("Guarda", "Administrador")
                .requestMatchers("/mis-filiales", "/vehiculo/**", "/mantenimiento/**", "/reserva/**").hasRole("Residente")
                .anyRequest().authenticated());
        http.formLogin(form -> form.loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true").permitAll())
                .logout(logout -> logout.logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
                .exceptionHandling(exceptions -> exceptions.accessDeniedPage("/acceso_denegado"));
        return http.build();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Autowired
    public void configurerGlobal(AuthenticationManagerBuilder builder,
            @Lazy PasswordEncoder passwordEncoder, @Lazy UserDetailsService userDetailsService) throws Exception {
        builder.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }
}
