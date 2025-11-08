package com.example.Digital_Library.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

//Redis imports
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@EnableWebSecurity
public class CommonConfig {


    /**
     * Creates a BCryptPasswordEncoder bean for hashing and verifying passwords.
     * @return PasswordEncoder instance.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    // 2. Authentication Manager Bean (Resolves the Circular Dependency with UserService)

    /**
     * Exposes the AuthenticationManager as a Bean.
     * UserDetailsService is injected as a method parameter, breaking the cycle.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            HttpSecurity httpSecurity,
            // Spring injects the UserDetailsService (UserService) here when needed.
            UserDetailsService userDetailsService) throws Exception {

        AuthenticationManagerBuilder authenticationManagerBuilder =
                httpSecurity.getSharedObject(AuthenticationManagerBuilder.class);

        // Configure AuthenticationManager to use the injected UserDetailsService and PasswordEncoder bean.
        authenticationManagerBuilder
                .userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());

        return authenticationManagerBuilder.build();
    }


    // 3. Security Filter Chain Bean (for authorization/endpoint rules)

    /**
     * Defines the Security Filter Chain, replacing WebSecurityConfigurerAdapter.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        // Use IF_REQUIRED or ALWAYS for session-based authentication
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )

                .authorizeHttpRequests(authorize -> authorize
                        // PUBLIC ENDPOINTS
                        .requestMatchers("/user/register", "/user/login", "/user/register/admin").permitAll()

                        // BOOK ENDPOINTS
                        .requestMatchers(HttpMethod.GET, "/books/**").hasAnyAuthority("ADMIN", "STUDENT")
                        .requestMatchers(HttpMethod.POST, "/books").hasAuthority("ADMIN")

                        // ADMIN ENDPOINTS
                        .requestMatchers(HttpMethod.POST, "/admin").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/admin/me").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/admin/process_request/**").hasAuthority("ADMIN")

                        // STUDENT ENDPOINTS
                        .requestMatchers(HttpMethod.GET, "/students/me").hasAuthority("STUDENT")

                        // Catch-all: All other requests must be authenticated
                        .anyRequest().authenticated()
                );

        return http.build();
    }

/*
    Not required as Spring Boot auto-configures it. Follows best practices
    @Bean
    public LettuceConnectionFactory getRedisFactory() {
        // You should use @Value to load these properties from application.properties
        RedisStandaloneConfiguration redisConfiguration = new RedisStandaloneConfiguration(
                "localhost", 6379 // REPLACE with actual HOST and PORT
        );
        // REPLACE with your actual password
        redisConfiguration.setPassword("");

        LettuceConnectionFactory lettuceConnectionFactory = new LettuceConnectionFactory(redisConfiguration);
        lettuceConnectionFactory.afterPropertiesSet();
        return lettuceConnectionFactory;
    }

 */

    @Bean
    public RedisTemplate<String, Object> getRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);

        // FIX: Use a custom ObjectMapper to enable default typing
        ObjectMapper objectMapper = new ObjectMapper();
        // This tells Jackson to embed type information into the JSON, preventing deserialization errors.
        objectMapper.activateDefaultTyping(
                objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );

        GenericJackson2JsonRedisSerializer jsonSerializer =
                new GenericJackson2JsonRedisSerializer(objectMapper); // Use the configured ObjectMapper
        redisTemplate.setValueSerializer(jsonSerializer); // Use the 'jsonSerializer' variable
        redisTemplate.setHashValueSerializer(jsonSerializer);

        // Key serialization
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());

        return redisTemplate;
    }
}