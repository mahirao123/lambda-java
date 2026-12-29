package com.springboot.scm.helpers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeImpl.EmployeePrincipal;
import com.springboot.scm.services.ImageService;

@Component
public class EmployeeHelper {

	@Autowired
	private ImageService imageService;
	
    public static EmployeeDetails getLoggedInEmployee() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof EmployeePrincipal employeePrincipal) {
            return employeePrincipal.getEmployee();
        }

        return null;
    }
    
    
    
    
}