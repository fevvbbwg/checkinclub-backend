package com.checkinclub.checkinclub_back.global.config;

import com.checkinclub.checkinclub_back.global.security.JwtAuthenticationFilter;
import com.checkinclub.checkinclub_back.global.security.JwtTokenProvider;
import com.checkinclub.checkinclub_back.global.security.OAuth2SuccessHandler;
import com.checkinclub.checkinclub_back.service.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2SuccessHandler oauth2SuccessHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // 1. CORS 설정 활성화
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 2. CSRF 비활성화 (Rest API 기준)
                .csrf(csrf -> csrf.disable())
                // 3. 세션 사용 안 함 (JWT 사용)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Swagger UI 및 관련 주소 허용
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-resources/**", "/webjars/**").permitAll()
                        .requestMatchers("/api/auth/**", "/login/**", "/oauth2/**").permitAll() // OAuth 관련 경로 추가 허용
                        // 소셜 기능 API 허용
                        .requestMatchers("/query/crews/created/me").authenticated()
                        .requestMatchers("/query/crews/joined/me").authenticated()
                        .requestMatchers("/query/crews/me").authenticated()
                        .requestMatchers("/crew/**").permitAll()
                        .requestMatchers("/feeds/**").permitAll()
                        .requestMatchers("/images/**").permitAll()
                        .requestMatchers("/query/**").permitAll()

                        .requestMatchers("/images/**").permitAll()
                        // 기존 API 주소 허용
                        .requestMatchers("/users", "/users/**").permitAll()
                        .requestMatchers("/actions", "/actions/**").permitAll()
                        .requestMatchers("/goals", "/goals/**").permitAll()
                        //.requestMatchers("/home", "/home/**").permitAll()
                        .requestMatchers("/home", "/home/**").authenticated()
                        // 그 외 요청은 인증 필요
                        .anyRequest().authenticated()
                )
                . oauth2Login(oauth2 -> oauth2
                .authorizationEndpoint(authorization -> authorization
                        .baseUri("/oauth2/authorization")
                )
                .userInfoEndpoint(userInfo -> userInfo
                        .userService(customOAuth2UserService)
                )
                // 성공 시 리다이렉트 처리를 우리가 만든 핸들러에게 완전히 맡깁니다.
                .successHandler(oauth2SuccessHandler)
        )
                // 4. JWT 필터 추가
                .addFilterBefore(jwtAuthenticationFilter(),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 모든 도메인에서의 요청 허용 (캡스톤 프로젝트 테스트용)
        // Credentials가 true일 때는 AllowedOriginPatterns를 사용해야 함
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));

        configuration.setExposedHeaders(Arrays.asList("Authorization"));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtTokenProvider);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
