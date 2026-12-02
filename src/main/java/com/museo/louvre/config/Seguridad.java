package com.museo.louvre.config;

import com.museo.louvre.entity.CodigoRol;
import com.museo.louvre.repository.Aprobaciones;
import com.museo.louvre.repository.Usuarios;
import com.museo.louvre.security.CuentaVigente;
import com.museo.louvre.security.Identidad;
import com.museo.louvre.service.Bitacora;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class Seguridad {

    @Bean
    PasswordEncoder codificadorPassword() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, Usuarios usuarios, Aprobaciones aprobaciones, Bitacora bitacora) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/museo", "/exposiciones", "/exposiciones/**", "/registro", "/login",
                        "/css/**", "/js/**", "/images/**", "/vendor/**", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/empleado/**").hasRole("EMPLEADO")
                .requestMatchers("/cliente/**").hasRole("CLIENTE")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("correo")
                .passwordParameter("password")
                .successHandler(alEntrar(bitacora))
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/salir")
                .logoutSuccessUrl("/login?salir")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .sessionManagement(ses -> ses
                .sessionFixation(fix -> fix.migrateSession())
            )
            .addFilterAfter(new CuentaVigente(usuarios, aprobaciones), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private AuthenticationSuccessHandler alEntrar(Bitacora bitacora) {
        return (req, res, auth) -> {
            Identidad id = (Identidad) auth.getPrincipal();
            bitacora.registrar(id.getUsername(), "INICIO_SESION", req, "Usuario", id.getId(),
                    "Ingreso al sistema con rol " + id.getRol());
            String destino = switch (id.getRol()) {
                case ADMINISTRADOR -> "/admin";
                case EMPLEADO -> "/empleado";
                case CLIENTE -> "/cliente";
            };
            res.sendRedirect(req.getContextPath() + destino);
        };
    }
}