package com.springboot.scm.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import com.springboot.scm.employeeImpl.EmployeeSecurityUserDetailService;
import com.springboot.scm.services.impl.SecurityCostomUserDetailService;

@Configuration
public class SecurityConfig {

    @Autowired
    private EmployeeSecurityUserDetailService employeeDetailService;

    @Autowired
    private SecurityCostomUserDetailService userDetailService;

    @Autowired
    private OAuthAthenticationSuccessHandler handler;

    @Autowired
    private RoleBasedAuthenticationSuccessHandler successHandler;

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ==============================
    // Employee Authentication Provider
    // ==============================
    @Bean
    AuthenticationProvider employeeAuthenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(
                employeeDetailService);

        provider.setPasswordEncoder(
                passwordEncoder);

        return provider;
    }

    // ==============================
    // User Authentication Provider
    // ==============================
    @Bean
    AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(
                userDetailService);

        provider.setPasswordEncoder(
                passwordEncoder);

        return provider;
    }

    // ==============================
    // ADMIN SECURITY
    // ==============================
    @Bean
    @Order(1)
    SecurityFilterChain adminSecurity(
            HttpSecurity http)
            throws Exception {

        http
        .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            )
            .securityMatcher("/admin/**")

            .authorizeHttpRequests(auth -> {

                auth.requestMatchers(
                        "/admin/login")
                        .permitAll();

                auth.anyRequest()
                        .hasRole("ADMIN");
            })

            .formLogin(login -> {

                login.loginPage(
                        "/admin/login");

                login.loginProcessingUrl(
                        "/admin/authenticate");

                login.successHandler(
                        successHandler);

                login.failureUrl(
                        "/admin/login?error=true");

                login.usernameParameter(
                        "email");

                login.passwordParameter(
                        "password");
            })

            .logout(logout -> {

                logout.logoutUrl(
                        "/admin/logout");

                logout.logoutSuccessUrl(
                        "/admin/login?logout=true");
            })

            .csrf(
                    AbstractHttpConfigurer::disable);

        return http.build();
    }
    
    

    // ==============================
    // General MANAGER SECURITY
    // ==============================
    @Bean
    @Order(2)
    SecurityFilterChain newsManagerSecurity(
            HttpSecurity http)
            throws Exception {

        http
        .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            )
            .securityMatcher(
                    "/newsManager/**")

            .authorizeHttpRequests(auth -> {

                auth.requestMatchers(
                        "/employee/login")
                        .permitAll();

                auth.anyRequest()
                        .hasAnyRole("NEWS MANAGER","ADMIN");
            })

            .formLogin(login -> {

                login.loginPage(
                        "/employee/login");

                login.loginProcessingUrl(
                        "/employee/authenticate");

                login.successHandler(
                        successHandler);

                login.failureUrl(
                        "/employee/login?error=true");  

                login.usernameParameter(
                        "email");

                login.passwordParameter(
                        "password");
            })

            .logout(logout -> {

                logout.logoutUrl(
                        "/employee/logout");

                logout.logoutSuccessUrl(
                        "/employee/login?logout=true");
            })

            .csrf(
                    AbstractHttpConfigurer::disable);

        return http.build();
    }
    
    // ==============================
    //  EDITORS SECURITY
    // ==============================
     
    @Bean
    @Order(3)
    SecurityFilterChain editorSecurity(
            HttpSecurity http)
            throws Exception {

        http
        .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            )
            .securityMatcher(
                    "/editor/**")

            .authorizeHttpRequests(auth -> {

                auth.requestMatchers(
                        "/employee/login")
                        .permitAll();

                auth.anyRequest()
                        .hasAnyRole("EDITOR","NEWS MANAGER","TECH","HR","ADMIN","REPORTER","WRITER");
            })

            .formLogin(login -> {

                login.loginPage(
                        "/employee/login");

                login.loginProcessingUrl(
                        "/employee/authenticate");

                login.successHandler(
                        successHandler);

                login.failureUrl(
                        "/employee/login?error=true");

                login.usernameParameter(
                        "email");

                login.passwordParameter(
                        "password");
            })

            .logout(logout -> {

                logout.logoutUrl(
                        "/employee/logout");

                logout.logoutSuccessUrl(
                        "/employee/login?logout=true");
            })

            .csrf(
                    AbstractHttpConfigurer::disable);

        return http.build();
    }
    
    // ==============================
    //  REPORTER SECURITY
    // ==============================
    @Bean
    @Order(4)
    SecurityFilterChain productionTeamReporterSecurity(
            HttpSecurity http)
            throws Exception {

        http
        .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            )
            .securityMatcher(
                    "/writer/**")

            .authorizeHttpRequests(auth -> {

                auth.requestMatchers(
                        "/employee/login")
                        .permitAll();

                auth.anyRequest()
                        .hasAnyRole("PODCASTER","ANCHOR","NEWS MANAGER","HR","TECH","ADMIN","REPORTER","EDITOR","WRITER");
            })

            .formLogin(login -> {

                login.loginPage(
                        "/employee/login");

                login.loginProcessingUrl(
                        "/employee/authenticate");

                login.successHandler(
                        successHandler);

                login.failureUrl(
                        "/employee/login?error=true");

                login.usernameParameter(
                        "email");

                login.passwordParameter(
                        "password");
            })

            .logout(logout -> {

                logout.logoutUrl(
                        "/employee/logout");

                logout.logoutSuccessUrl(
                        "/employee/login?logout=true");
            })

            .csrf(
                    AbstractHttpConfigurer::disable);

        return http.build();
    }
    // ==============================
    //  WRITER SECURITY
    // ==============================
    @Bean
    @Order(5)
    SecurityFilterChain productionTeamWriterSecurity(
    		HttpSecurity http)
    				throws Exception {
    	
    	http
    	.csrf(csrf -> csrf
    			.csrfTokenRepository(
    					CookieCsrfTokenRepository.withHttpOnlyFalse()
    					)
    			)
    	.securityMatcher(
    			"/writer/**")
    	
    	.authorizeHttpRequests(auth -> {
    		
    		auth.requestMatchers(
    				"/employee/login")
    		.permitAll();
    		
    		auth.anyRequest()
    		.hasAnyRole("PODCASTER","ANCHOR","NEWS MANAGER","HR","TECH","ADMIN","REPORTER","EDITOR","WRITER");
    	})
    	
    	.formLogin(login -> {
    		
    		login.loginPage(
    				"/employee/login");
    		
    		login.loginProcessingUrl(
    				"/employee/authenticate");
    		
    		login.successHandler(
    				successHandler);
    		
    		login.failureUrl(
    				"/employee/login?error=true");
    		
    		login.usernameParameter(
    				"email");
    		
    		login.passwordParameter(
    				"password");
    	})
    	
    	.logout(logout -> {
    		
    		logout.logoutUrl(
    				"/employee/logout");
    		
    		logout.logoutSuccessUrl(
    				"/employee/login?logout=true");
    	})
    	
    	.csrf(
    			AbstractHttpConfigurer::disable);
    	
    	return http.build();
    }
    
    // ==============================
    //  FINANCE SECURITY
    // ==============================
    @Bean
    @Order(6)
    SecurityFilterChain financeSecurity(
            HttpSecurity http)
            throws Exception {

        http
        .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            )
            .securityMatcher(
                    "/finance/**")

            .authorizeHttpRequests(auth -> {

                auth.requestMatchers(
                        "/employee/login")
                        .permitAll();

                auth.anyRequest()
                        .hasAnyRole("FINANCE","ADMIN","TECH");
            })

            .formLogin(login -> {

                login.loginPage(
                        "/employee/login");

                login.loginProcessingUrl(
                        "/employee/authenticate");

                login.successHandler(
                        successHandler);

                login.failureUrl(
                        "/employee/login?error=true");

                login.usernameParameter(
                        "email");

                login.passwordParameter(
                        "password");
            })

            .logout(logout -> {

                logout.logoutUrl(
                        "/employee/logout");

                logout.logoutSuccessUrl(
                        "/employee/login?logout=true");
            })

            .csrf(
                    AbstractHttpConfigurer::disable);

        return http.build();
    }
    
    // ==============================
    //  FINANCE SECURITY
    // ==============================
    @Bean
    @Order(7)
    SecurityFilterChain socialMeadiaSecurity(
            HttpSecurity http)
            throws Exception {

        http
        .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            )
            .securityMatcher(
                    "/socialMeadia/**")

            .authorizeHttpRequests(auth -> {

                auth.requestMatchers(
                        "/employee/login")
                        .permitAll();

                auth.anyRequest()
                        .hasAnyRole("SOCIAL_MEADIA","TECH","ADMIN");
            })

            .formLogin(login -> {

                login.loginPage(
                        "/employee/login");

                login.loginProcessingUrl(
                        "/employee/authenticate");

                login.successHandler(
                        successHandler);

                login.failureUrl(
                        "/employee/login?error=true");

                login.usernameParameter(
                        "email");

                login.passwordParameter(
                        "password");
            })

            .logout(logout -> {

                logout.logoutUrl(
                        "/employee/logout");

                logout.logoutSuccessUrl(
                        "/employee/login?logout=true");
            })

            .csrf(
                    AbstractHttpConfigurer::disable);

        return http.build();
    }
    
    // ==============================
    // COMMON USER SECURITY
    // ==============================
  

    // ==============================
    // EMPLOYEE SECURITY
    // ==============================
    @Bean
    @Order(8)
    SecurityFilterChain employeeSecurity(
            HttpSecurity http)
            throws Exception {

        http
        .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            )
            .securityMatcher("/employee/**")

            .authenticationProvider(
                    employeeAuthenticationProvider())

            .authorizeHttpRequests(auth -> {

                auth.requestMatchers(
                        "/employee/login",
                        "/employee/signup",
                        "/employee/do-employeeRegister")
                        .permitAll();

                auth.anyRequest()
                        .hasAnyRole(
                                
                        		"ADMIN",
                                "HR",
                                "TECH",
                                "PODCASTER",
                                "SOCIALMEDIA",
                                "EDITOR",
                                "OTHER",
                                "SALES",
                                "FINANCE",
                                "NEWS MANAGER",                             
                                "CUSTOMERCARE"
                                ,"REPORTER",
                                "WRITER");
            })

            .formLogin(login -> {

                // FIXED LOGIN URL
                login.loginPage(
                        "/employee/login");

                login.loginProcessingUrl(
                        "/employee/authenticate");

                login.successHandler(
                        successHandler);

                login.failureUrl(
                        "/employee/login?error=true");

                login.usernameParameter(
                        "email");

                login.passwordParameter(
                        "password");
            })

            .logout(logout -> {

                logout.logoutUrl(
                        "/employee/logout");

                logout.logoutSuccessUrl(
                        "/employee/login?logout=true");
            })

            .csrf(
                    AbstractHttpConfigurer::disable);

        return http.build();
    }

  
    // ==============================
    // HR SECURITY
    // ==============================
    @Bean
    @Order(9)
    SecurityFilterChain hrSecurity(
            HttpSecurity http)
            throws Exception {

        http
        .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            )
            .securityMatcher("/hr/**")

            .authorizeHttpRequests(auth -> {

                auth.requestMatchers(
                        "/employee/login")
                        .permitAll();

                auth.anyRequest()
                        .hasAnyRole("HR","MANAGER","TECH","ADMIN");
            })

            .formLogin(login -> {

                login.loginPage(
                        "/employee/login");

                login.loginProcessingUrl(
                        "/employee/authenticate");

                login.successHandler(
                        successHandler);

                login.failureUrl(
                        "/employee/login?error=true");

                login.usernameParameter(
                        "email");

                login.passwordParameter(
                        "password");
            })

            .logout(logout -> {

                logout.logoutUrl(
                        "/employee/logout");

                logout.logoutSuccessUrl(
                        "/employee/login?logout=true");
            })

            .csrf(
                    AbstractHttpConfigurer::disable);

        return http.build();
    }
    // ==============================
    // TECH SUPPORT SECURITY
    // ==============================
    @Bean
    @Order(10)
    SecurityFilterChain techSupportSecurity(
    		HttpSecurity http)
    				throws Exception {
    	
    	http
    	.csrf(csrf -> csrf
    			.csrfTokenRepository(
    					CookieCsrfTokenRepository.withHttpOnlyFalse()
    					)
    			)
    	.securityMatcher("/tech/**")
    	
    	.authorizeHttpRequests(auth -> {
    		
    		auth.requestMatchers(
    				"/employee/login")
    		.permitAll();
    		
    		auth.anyRequest()
    		.hasAnyRole("TECH","HR","MANAGER","ADMIN");
    	})
    	
    	.formLogin(login -> {
    		
    		login.loginPage(
    				"/employee/login");
    		
    		login.loginProcessingUrl(
    				"/employee/authenticate");
    		
    		login.successHandler(
    				successHandler);
    		
    		login.failureUrl(
    				"/employee/login?error=true");
    		
    		login.usernameParameter(
    				"email");
    		
    		login.passwordParameter(
    				"password");
    	})
    	
    	.logout(logout -> {
    		
    		logout.logoutUrl(
    				"/employee/logout");
    		
    		logout.logoutSuccessUrl(
    				"/employee/login?logout=true");
    	})
    	
    	.csrf(
    			AbstractHttpConfigurer::disable);
    	
    	return http.build();
    }
   
    // CUSTOMER CARE SECURITY
    // ==============================
    @Bean
    @Order(11)
    SecurityFilterChain customerCareSecurity(
    		HttpSecurity http)
    				throws Exception {
    	
    	http
    	.csrf(csrf -> csrf
    			.csrfTokenRepository(
    					CookieCsrfTokenRepository.withHttpOnlyFalse()
    					)
    			)
    	.securityMatcher("/customercare/**")
    	
    	.authorizeHttpRequests(auth -> {
    		
    		auth.requestMatchers(
    				"/employee/login")
    		.permitAll();
    		
    		auth.anyRequest()
    		.hasAnyRole("CUSTOMERCARE","TECH","HR","NEWS MANAGER","ADMIN","FINANCE");
    	})
    	
    	.formLogin(login -> {
    		
    		login.loginPage(
    				"/employee/login");
    		
    		login.loginProcessingUrl(
    				"/employee/authenticate");
    		
    		login.successHandler(
    				successHandler);
    		
    		login.failureUrl(
    				"/employee/login?error=true");
    		
    		login.usernameParameter(
    				"email");
    		
    		login.passwordParameter(
    				"password");
    	})
    	
    	.logout(logout -> {
    		
    		logout.logoutUrl(
    				"/employee/logout");
    		
    		logout.logoutSuccessUrl(
    				"/employee/login?logout=true");
    	})
    	
    	.csrf(
    			AbstractHttpConfigurer::disable);
    	
    	return http.build();
    }

    
@Bean
@Order(12)
SecurityFilterChain commonSecurity(
        HttpSecurity http)
        throws Exception {

    http

        // ADD THIS
    .csrf(csrf -> csrf
            .csrfTokenRepository(
                CookieCsrfTokenRepository.withHttpOnlyFalse()
            )
        )
        .authenticationProvider(
                authenticationProvider())
        .exceptionHandling(exception -> exception

        	    .authenticationEntryPoint((request, response, authException) ->
        	        response.sendError(
        	            HttpStatus.UNAUTHORIZED.value(),
        	            "Unauthorized"
        	        )
        	    )

        	    .accessDeniedHandler((request, response, accessDeniedException) ->
        	        response.sendError(
        	            HttpStatus.FORBIDDEN.value(),
        	            "Forbidden"
        	        )
        	    )
        	)

        .authorizeHttpRequests(auth -> {

            auth.requestMatchers(
                    "/",
                    "/error",
                    "/home",
                    "/login",
                    "/signup",
                    "/register",
                    "/employee/signup",
                    "/employeeRegister",
                    "/do-register",
                    "/css/**",
                    "/js/**",
                    "/images/**")
                    .permitAll();

            auth.requestMatchers(
                    "/user/**")
                    .hasRole("USER");

            auth.anyRequest()
                    .permitAll();
        });

    http.formLogin(login -> {

        login.loginPage("/login");

        login.loginProcessingUrl(
                "/authenticate");

        login.successHandler(
                successHandler);

        login.failureUrl(
                "/login?error=true");

        login.usernameParameter(
                "email");

        login.passwordParameter(
                "password");
    });
 
    // OAuth Login
    http.oauth2Login(oauth -> {

        oauth.loginPage("/login");

        oauth.userInfoEndpoint(userInfo ->
                userInfo.userService(
                        customOAuth2UserService));

        oauth.successHandler(handler);
    });

    // Logout
    http.logout(logout -> {

        logout.logoutUrl(
                "/do-logout");

        logout.logoutSuccessUrl(
                "/login?logout=true");
    });

    http.csrf(
            AbstractHttpConfigurer::disable);

    return http.build();
}
}