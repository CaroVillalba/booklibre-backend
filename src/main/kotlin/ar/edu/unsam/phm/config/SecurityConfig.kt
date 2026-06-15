package ar.edu.unsam.phm.config

import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.security.JWTAuthenticationFilter
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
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
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig {

    @Autowired
    lateinit var jwtAuthenticationFilter: JWTAuthenticationFilter

    @Value("\${cors.allowed-origins}")
    private lateinit var allowedOrigins: String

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
                //graphql
                it.requestMatchers("/graphiql").permitAll()
                it.requestMatchers("/graphql").permitAll()

                // Libros → solo publicadores
                it.requestMatchers("/v1/libros/*/edicion")
                    .hasAnyAuthority(TipoUsuario.PUBLICADOR.name, TipoUsuario.LECTOR_PUBLICADOR.name)

                it.requestMatchers(HttpMethod.POST, "/v1/libros")
                    .hasAnyAuthority(TipoUsuario.PUBLICADOR.name, TipoUsuario.LECTOR_PUBLICADOR.name)

                it.requestMatchers(HttpMethod.PATCH, "/v1/libros/*")
                    .hasAnyAuthority(TipoUsuario.PUBLICADOR.name, TipoUsuario.LECTOR_PUBLICADOR.name)

                it.requestMatchers(HttpMethod.DELETE, "/v1/libros/*")
                    .hasAnyAuthority(TipoUsuario.PUBLICADOR.name, TipoUsuario.LECTOR_PUBLICADOR.name)

                // Reservas → solo lectores
                it.requestMatchers(HttpMethod.POST, "/v1/reservas")
                    .hasAnyAuthority(TipoUsuario.LECTOR.name, TipoUsuario.LECTOR_PUBLICADOR.name)

                it.requestMatchers(HttpMethod.POST, "/v1/reservas/*/resenia")
                    .hasAnyAuthority(TipoUsuario.LECTOR.name, TipoUsuario.LECTOR_PUBLICADOR.name)

                it.anyRequest().authenticated()
            }
            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
            .formLogin { it.disable() }
            .logout { it.disable() }
            .exceptionHandling(Customizer.withDefaults())
            .build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun corsConfigurer(): WebMvcConfigurer {
        return object : WebMvcConfigurer {
            override fun addCorsMappings(registry: CorsRegistry) {

                val origins = allowedOrigins.split(",").toTypedArray()

                registry.addMapping("/**")
                    .allowedOrigins(*origins)
                    .allowedHeaders("*")

                    .allowedMethods("POST", "GET", "PATCH", "DELETE", "OPTIONS")
                    .allowCredentials(true)
                    .exposedHeaders("WWW-Authenticate")
            }
        }
    }
}