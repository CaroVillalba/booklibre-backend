package ar.edu.unsam.phm.config

import ar.edu.unsam.phm.exception.UserNotFoundException
import ar.edu.unsam.phm.repository.UsuarioRepository
import ar.edu.unsam.phm.security.JWTAuthorizationFilter
import org.springframework.beans.factory.annotation.Autowired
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
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
class SecurityConfig {
    @Autowired
    lateinit var jwtAuthorizationFilter: JWTAuthorizationFilter

    @Bean
    fun securityFilterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        return httpSecurity
            .cors(Customizer.withDefaults())
            .csrf { it.disable() }
            .authorizeHttpRequests {
                // públicos
                it.requestMatchers("/v1/auth/**").permitAll()
                it.requestMatchers("/error").permitAll()
                it.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Lectura → cualquier usuario autenticado
                it.requestMatchers(HttpMethod.GET, "/v1/**").authenticated()

                // Libros → solo publicadores
                it.requestMatchers(HttpMethod.POST, "/v1/libros")
                    .hasAnyAuthority("PUBLICADOR", "LECTOR_PUBLICADOR")

                it.requestMatchers(HttpMethod.PATCH, "/v1/libros/**")
                    .hasAnyAuthority("PUBLICADOR", "LECTOR_PUBLICADOR")

                it.requestMatchers(HttpMethod.DELETE, "/v1/libros/**")
                    .hasAnyAuthority("PUBLICADOR", "LECTOR_PUBLICADOR")

                // Reservas → solo lectores
                it.requestMatchers(HttpMethod.POST, "/v1/reservas")
                    .hasAnyAuthority("LECTOR", "LECTOR_PUBLICADOR")

                // Todo lo demás requiere estar logueado
                it.anyRequest().authenticated()
            }
            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            // agregado para JWT, si comentás estas dos líneas tendrías Basic Auth
            .addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter::class.java)
            .httpBasic(Customizer.withDefaults())
            .formLogin { it.disable() }
            .logout { it.disable() }
            .exceptionHandling(Customizer.withDefaults())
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
