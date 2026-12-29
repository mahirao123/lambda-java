package com.springboot.scm.employeeController;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.SocialMediaUrls;
import com.springboot.scm.forms.EmployeeForm;
import com.springboot.scm.forms.EmployeeSearchForm;
import com.springboot.scm.forms.PasswordResetForm;
import com.springboot.scm.helpers.AppConstants;
import com.springboot.scm.helpers.EmployeeHelper;
import com.springboot.scm.helpers.Message;
import com.springboot.scm.helpers.MessageType;
import com.springboot.scm.helpers.UserAlreadyExistsException;
import com.springboot.scm.services.ImageService;
import com.springboot.scm.services.SocialMediaUrlsService;
import com.springboot.scm.validator.CreateGroup;
import com.springboot.scm.validator.UpdateGroup;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/employee")
public class EmployeeController {
	
    @Autowired
    private PasswordEncoder passwordEncoder;
	
	@Autowired
	private ImageService imageService;

    @Autowired
    private EmployeeService employeeService;
    
    

    //login employee
    @RequestMapping("/login")
    public String employeeLogin(Model model) {
    	
        EmployeeForm employeeForm = new EmployeeForm();

        model.addAttribute("employee", employeeForm);
    	
    	return "employeeFile/login";
    }
    

    
    @RequestMapping("/manager/dashboard")
    public String managerDashboaed() {
    	
    	return "manager/dashboard";
    }
    
    @RequestMapping("/management/dashboard")
    public String managementDashboaed() {
    	
    	return "management/dashboard";
    }
    
//    @RequestMapping("/developer/dashboard")
//    public String developerDashboaed() {
//    	
//    	return "developer_department/dashboard";
//    }
    
    @RequestMapping("/sales/dashboard")
    public String salesDashboaed() {
    	
    	return "sales_department/dashboard";
    }
    
    @RequestMapping("/finance/dashboard")
    public String financeDashboaed() {
    	
    	return "finance/dashboard";
    }
    
    @RequestMapping("/productionTeam/dashboard")
    public String supportDashboaed() {
    	
    	return "productionTeam/dashboard";
    }
    
 
    
    @RequestMapping("/socialMeadia/dashboard")
    public String socialMediaDashboaed() {
    	
    	return "social_media/dashboard";
    }
    
  
	@GetMapping("/profile")
	public String employeeProfile(Model model, Authentication authentication) {

		String email = authentication.getName();

		Optional<EmployeeDetails> employee = employeeService.getEmployeeByEmail(email);

		if (employee.isPresent()) {
			model.addAttribute("employeeProfile", employee.get());
		} else {
			model.addAttribute("employeeProfile", null);
		}

		return "employeeFile/profile";
	}
    
	@RequestMapping("/password/reset/{employeeId}")
	public String updateEmployeePassword(
	        @PathVariable String employeeId,
	        Model model) {
	
	    EmployeeDetails employeeDetails =
	            employeeService
	                    .getByEmployeeId(employeeId)
	                    .orElseThrow(() ->
	                            new RuntimeException("Employee Not Found"));
	
	    PasswordResetForm passwordResetForm = new PasswordResetForm();
	
	    passwordResetForm.setEmail(employeeDetails.getEmail());
	
	    model.addAttribute("passwordResetForm", passwordResetForm);
	    model.addAttribute("employeeId", employeeId);
	
	    return "employeeFile/passwordReset";
	}
	
	@RequestMapping(value = "/password/do-reset/{employeeId}", method = RequestMethod.POST)
	public String processPasswordReset(
	
			@Validated(UpdateGroup.class) @ModelAttribute("passwordResetForm") PasswordResetForm passwordResetForm,
	
			BindingResult bindingResult,
	
			@PathVariable("employeeId") String employeeId,
	
			HttpSession session,
	
			Model model) {
	
		// =========================
		// Validation
		// =========================
	
		if (bindingResult.hasErrors()) {
	
			session.setAttribute("message",
					Message.builder().content("Please correct the following errors").type(MessageType.red).build());
	
			model.addAttribute("employeeId", employeeId);
	
			return "employeeFile/passwordReset";
		}
	
		try {
	
			// =========================
			// Find Employee
			// =========================
	
			EmployeeDetails employeeDetails = employeeService.getByEmployeeId(employeeId)
					.orElseThrow(() -> new RuntimeException("Employee Not Found"));
	
			// =========================
			// Get Form Values
			// =========================
	
			String email = passwordResetForm.getEmail();
			String password = passwordResetForm.getPassword();
			String confirmPassword = passwordResetForm.getConfirmPassword();
	
			// =========================
			// Check Email
			// =========================
	
			if (email == null || email.isBlank()) {
	
				model.addAttribute("error", "Email is required.");
	
				model.addAttribute("employeeId", employeeId);
	
				return "employeeFile/passwordReset";
			}
	
			if (!employeeDetails.getEmail().equalsIgnoreCase(email.trim())) {
	
				model.addAttribute("error", "Email does not match the employee record.");
	
				model.addAttribute("employeeId", employeeId);
	
				return "employeeFile/passwordReset";
			}
	
			// =========================
			// Check Password
			// =========================
	
			if (password == null || password.isBlank()) {
	
				model.addAttribute("error", "Password is required.");
	
				model.addAttribute("employeeId", employeeId);
	
				return "employeeFile/passwordReset";
			}
	
			// =========================
			// Check Confirm Password
			// =========================
	
			if (confirmPassword == null || confirmPassword.isBlank()) {
	
				model.addAttribute("error", "Confirm password is required.");
	
				model.addAttribute("employeeId", employeeId);
	
				return "employeeFile/passwordReset";
			}
	
			// =========================
			// Compare Password
			// =========================
	
			if (!password.equals(confirmPassword)) {
	
				model.addAttribute("error", "Password and confirm password do not match.");
	
				model.addAttribute("employeeId", employeeId);
	
				return "employeeFile/passwordReset";
			}
	
			// =========================
			// Password Matched
			// =========================
	
	
	
			employeeDetails.setPassword(passwordEncoder.encode(password));
	
			employeeService.updateEmployeeDetails(employeeDetails);
	
			// =========================
			// Success Message
			// =========================
	
			Message message = Message.builder().content("Password updated successfully").type(MessageType.green).build();
	
			session.setAttribute("message", message);
	
			// =========================
			// Redirect
			// =========================
	
			return "redirect:/employee/password/reset/" + employeeId;
	
		} catch (Exception e) {
	
			e.printStackTrace();
	
			model.addAttribute("error", e.getMessage());
	
			model.addAttribute("passwordResetForm", passwordResetForm);
	
			model.addAttribute("employeeId", employeeId);
	
			return "employeeFile/passwordReset";
		}
	}


	// Employee views their own ID card; HR can view employee ID cards.
	
	@GetMapping("/id-card/{employeeId}")
	public String viewMyIdCard(
	        @PathVariable("employeeId") String employeeId,
	        Authentication authentication,
	        Model model) {
	
	    if (authentication == null || !authentication.isAuthenticated()) {
	        throw new ResponseStatusException(
	                HttpStatus.UNAUTHORIZED, "Please log in first");
	    }
	
	    EmployeeDetails employee = employeeService.getByEmployeeId(employeeId)
	            .orElseThrow(() -> new ResponseStatusException(
	                    HttpStatus.NOT_FOUND, "Employee not found"));
	
	    // Check whether the logged-in employee is HR
	    boolean isHR = authentication.getAuthorities().stream()
	            .anyMatch(authority ->
	                    authority.getAuthority().equals("ROLE_HR"));
	
	    // Employee can view only their own ID card
	    if (!isHR && !employee.getEmail().equalsIgnoreCase(authentication.getName())) {
	        throw new ResponseStatusException(
	                HttpStatus.FORBIDDEN,
	                "You are not authorized to view this ID card");
	    }
	
	    // Do not allow inactive employees to use their ID card
	    if (!employee.isEnabled() || !employee.isIdCard()) {
	        throw new ResponseStatusException(
	                HttpStatus.FORBIDDEN,
	                "This employee's ID card is inactive or disabled");
	    }
	
	    model.addAttribute("employee", employee);
	
	    return "employeeFile/employee-id-card";
	}
	
} 
