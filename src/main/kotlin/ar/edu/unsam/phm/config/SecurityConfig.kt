package ar.edu.unsam.phm.config

import ar.edu.unsam.phm.security.JwtAuthenticationFilter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfigurationSource

@Configuration
@EnableWebSecurity
class SecurityConfig(private val jwtAuthenticationFilter: JwtAuthenticationFilter) {

    // Define cómo se hashean las contraseñas antes de guardarlas en la DB
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun securityFilterChain(http: HttpSecurity, corsConfigurationSource: CorsConfigurationSource): SecurityFilterChain {
        http
            .cors { it.configurationSource(corsConfigurationSource) }
            .csrf { it.disable() }
            .sessionManagement {
                // NO guardaremos estado en el servidor
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            .authorizeHttpRequests { auth ->
                // Rutas públicas (Login y Registro)
                auth.requestMatchers("/v1/auth/**").permitAll()

                // Jerarquía de Roles:
                // El filtro inyecta "ROLE_LECTOR", "ROLE_PUBLICADOR", etc.
                auth.requestMatchers("/v1/libros/publicar").hasAnyRole("PUBLICADOR", "LECTOR_PUBLICADOR")
                auth.requestMatchers("/v1/reservas/**").hasAnyRole("LECTOR", "LECTOR_PUBLICADOR")

                // Cualquier otra ruta requiere estar logueado
                auth.anyRequest().authenticated()
            }
            // Filtro personalizado antes del filtro estándar de Spring
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}