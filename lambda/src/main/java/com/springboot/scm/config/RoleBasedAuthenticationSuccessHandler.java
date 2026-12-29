package com.springboot.scm.config;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        for (GrantedAuthority authority :
                authentication.getAuthorities()) {

            String role =
                    authority.getAuthority();

            System.out.println(
                    "Logged in Role: " + role);

            // ADMIN Redirect
            if (role.equals("ROLE_ADMIN")) {

                response.sendRedirect(
                        "/admin/dashboard");
                return;
            }

            // USER Redirect
            if (role.equals("ROLE_USER")) {

                response.sendRedirect(
                        "/user/profile");
                return;
            }

            // EMPLOYEE HR Redirect
            if (role.equals("ROLE_HR")) {

                response.sendRedirect(
                        "/hr/dashboard");
                return;
            }
            
            // EMPLOYEE TECH SUPPORT Redirect
            if (role.equals("ROLE_TECH")) {
            	
            	response.sendRedirect(
            			"/tech/dashboard");
            	return;
            }

            // Customer care Redirect
            if (role.equals("ROLE_CUSTOMERCARE")) {

                response.sendRedirect(
                        "/customercare/dashboard");
                return;
            }
            
            // NEWS MANAGER Redirect
            if (role.equals("ROLE_NEWS MANAGER")) {

                response.sendRedirect(
                        "/newsManager/dashboard");
                return;
            }
            
            //MEDIA MANAGER Redirect
            if (role.equals("ROLE_MEDIA MANAGER")) {
            	
            	response.sendRedirect(
            			"/mediaManager/dashboard");
            	return;
            }
            
            // Editor Redirect
            if (role.equals("ROLE_EDITOR")) {

                response.sendRedirect(
                        "/editor/dashboard");
                return;
            }
            
            // REPORTER Redirect
            if (role.equals("ROLE_REPORTER")) {
            	
            	response.sendRedirect(
            			"/reporter/dashboard");
            	return;
            }
            
            // WRITER Redirect
            if (role.equals("ROLE_WRITER")) {
            	
            	response.sendRedirect(
            			"/writer/dashboard");
            	return;
            }
            
            // ANCHOR Redirect
            if (role.equals("ROLE_ANCHOR")) {
            	
            	response.sendRedirect(
            			"/anchor/dashboard");
            	return;
            }


            // FINANCE Redirect
            if (role.equals("ROLE_FINANCE")) {

                response.sendRedirect(
                        "/finance/dashboard");
                return;
            }

            // PODCASTER Redirect
            if (role.equals("ROLE_PODCASTER")) {

                response.sendRedirect(
                        "production/podcastDashboard");
                return;
            }
            
            // ANCHOR Redirect
            if (role.equals("ROLE_ANCHOR")) {
            	
            	response.sendRedirect(
            			"production/anchorDashboard");
            	return;
            }

            // sales Redirect
            if (role.equals("ROLE_SALES")) {

                response.sendRedirect(
                        "/employee/sales/dashboard");
                return;
            }

            // SOCIAL MEDIA Redirect
            if (role.equals("ROLE_SOCIAL_MEDIA")) {

                response.sendRedirect(
                        "/socialMeadia/dashboard");
                return;
            }
        }

        // Default redirect
        response.sendRedirect("/home");
    }
}