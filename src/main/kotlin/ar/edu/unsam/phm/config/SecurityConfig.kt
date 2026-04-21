package ar.edu.unsam.phm.config

import ar.edu.unsam.phm.exception.UserNotFoundException
import ar.edu.unsam.phm.repository.UsuarioRepository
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
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetailsService

@Configuration
@EnableWebSecurity
class SecurityConfig {
    @Bean
    fun securityFilterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        return httpSecurity
            .cors(Customizer.withDefaults())
            .csrf { it.disable() }
            .authorizeHttpRequests {
                // públicos
                it.requestMatchers("/login").permitAll()
                it.requestMatchers("/register").permitAll()
                it.requestMatchers("/error").permitAll()
                it.requestMatchers(HttpMethod.OPTIONS).permitAll()

                // temporal para poder loguear y registrar sin jwt
                it.requestMatchers("/v1/auth/**").permitAll()
                // roles
                it.requestMatchers(HttpMethod.POST, "/v1/libros").hasAnyAuthority("PUBLICADOR", "LECTOR_PUBLICADOR")
                it.requestMatchers(HttpMethod.PATCH, "/v1/libros/**").hasAnyAuthority("PUBLICADOR", "LECTOR_PUBLICADOR")
                it.requestMatchers(HttpMethod.DELETE, "/v1/libros/**").hasAnyAuthority("PUBLICADOR", "LECTOR_PUBLICADOR")
                it.requestMatchers(HttpMethod.POST, "/v1/reservas").hasAnyAuthority("LECTOR", "LECTOR_PUBLICADOR")
                    // todo lo demás requiere auth
                    .anyRequest().authenticated()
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
    fun userDetailsService(usuarioRepository: UsuarioRepository): UserDetailsService {
        return UserDetailsService { email ->
            val usuario = usuarioRepository.searchByExactEmail(email)
                ?: throw UserNotFoundException("Usuario no encontrado")

            org.springframework.security.core.userdetails.User(
                usuario.email,
                usuario.password,
                listOf(SimpleGrantedAuthority(usuario.tipoUsuario.name))
            )
        }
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
