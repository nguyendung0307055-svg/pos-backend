package com.example.posbackend.config;

import com.example.posbackend.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(
            org.springframework.security.config.annotation.web.builders.HttpSecurity http
    ) throws Exception {

        http
                // ✅ CORS dùng CorsConfig.corsConfigurationSource() (KHÔNG define bean corsConfigurationSource ở đây)
                .cors(Customizer.withDefaults())

                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // ✅ Preflight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ✅ Public
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // ✅ static uploads (nếu có)
                        .requestMatchers("/uploads/**").permitAll()

                        // =================================================
                        // ✅ POS / báo cáo / thông báo: CASHIER + ADMIN
                        // =================================================
                        .requestMatchers("/api/pos/**").hasAnyRole("ADMIN", "CASHIER")
                        .requestMatchers("/api/invoices/**").hasAnyRole("ADMIN", "CASHIER")
                        .requestMatchers("/api/reports/**").hasAnyRole("ADMIN", "CASHIER")
                        .requestMatchers("/api/notifications/**").hasAnyRole("ADMIN", "CASHIER")

                        // ✅ Xem danh sách sản phẩm / tồn kho: cả CASHIER + ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/products/**").hasAnyRole("ADMIN", "CASHIER")
                        .requestMatchers(HttpMethod.GET, "/api/inventory/**").hasAnyRole("ADMIN", "CASHIER")

                        // =================================================
                        // ✅ CHẤM CÔNG
                        // =================================================
                        // Nhân viên + admin: tự check-in / check-out cho chính mình
                        .requestMatchers("/api/attendance/check-in").hasAnyRole("CASHIER")
                        .requestMatchers("/api/attendance/check-out").hasAnyRole("CASHIER")
                        // Còn lại (xem / sửa chấm công) chỉ ADMIN
                        .requestMatchers("/api/attendance/**").hasAnyRole("ADMIN", "CASHIER")

                        // =================================================
                        // ✅ ADMIN-only (CRUD / import / điều chỉnh)
                        // =================================================
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .requestMatchers("/api/products/**").hasRole("ADMIN")
                        .requestMatchers("/api/inventory/**").hasRole("ADMIN")
                        .requestMatchers("/api/promotions/**").hasRole("ADMIN")

                        // Còn lại phải login
                        .anyRequest().authenticated()
                )

                .authenticationProvider(authenticationProvider)

                // ✅ QUAN TRỌNG: đọc Authorization: Bearer <token>
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
