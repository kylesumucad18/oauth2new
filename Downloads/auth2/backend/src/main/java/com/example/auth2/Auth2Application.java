package com.example.auth2;

import com.example.auth2.service.CustomOAuth2UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
public class Auth2Application {

	public static void main(String[] args) {
		SpringApplication.run(Auth2Application.class, args);
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, CustomOAuth2UserService customOAuth2UserService) throws Exception {
		http
			.csrf().disable() // For dev only; enable with frontend
			.authorizeHttpRequests(authz -> authz
				.requestMatchers("/", "/error", "/h2-console/**").permitAll()
				.anyRequest().authenticated()
			)
			.oauth2Login(oauth2 -> oauth2
				.userInfoEndpoint(userInfo -> userInfo
					.userService(customOAuth2UserService)
				)
				.defaultSuccessUrl("/profile", true)
			)
			.logout(logout -> logout.logoutSuccessUrl("/"))
			;
		// H2 console config
		http.headers().frameOptions().disable();
		return http.build();
	}
}
