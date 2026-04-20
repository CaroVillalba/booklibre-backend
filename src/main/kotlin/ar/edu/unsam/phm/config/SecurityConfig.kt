package ar.edu.unsam.phm.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import org.springframework.security.config.Customizer

@Configuration
@EnableWebSecurity
class SecurityConfig {
    @Bean
    fun securityFilterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        return httpSecurity
            .cors(Customizer.withDefaults())
            .csrf { it.disable() }
            .authorizeHttpRequests { auth ->
                // públicos
                auth.requestMatchers("/login").permitAll()
                auth.requestMatchers("/register").permitAll()
                auth.requestMatchers("/error").permitAll()
                auth.requestMatchers(HttpMethod.OPTIONS).permitAll()

                // roles
                auth.requestMatchers(HttpMethod.POST, "/v1/libros").hasAnyAuthority("PUBLICADOR", "LECTOR_PUBLICADOR")
                auth.requestMatchers(HttpMethod.PATCH, "/v1/libros/**").hasAnyAuthority("PUBLICADOR", "LECTOR_PUBLICADOR")
                auth.requestMatchers(HttpMethod.DELETE, "/v1/libros/**").hasAnyAuthority("PUBLICADOR", "LECTOR_PUBLICADOR")
                auth.requestMatchers(HttpMethod.POST, "/v1/reservas").hasAnyAuthority("LECTOR", "LECTOR_PUBLICADOR")

                // todo lo demás requiere auth
                auth.anyRequest().authenticated()
            }
            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            .httpBasic(Customizer.withDefaults())
            .formLogin { it.disable() }
            .logout { it.disable() }
            .build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun corsConfigurer(): WebMvcConfigurer {
        return object : WebMvcConfigurer {
            override fun addCorsMappings(registry: CorsRegistry) {
                registry.addMapping("/**")
                    .allowedOrigins("http://localhost:5173")
                    .allowedHeaders("*")
                    .allowedMethods("POST", "GET", "PATCH", "DELETE")
                    .allowCredentials(true)
                    .exposedHeaders("WWW-Authenticate")
            }
        }
    }
}
