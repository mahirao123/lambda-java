package com.springboot.scm.admin_controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeRepositories.EmployeeRepo;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.services.ComplainService;
import com.springboot.scm.services.ImageService;
import com.springboot.scm.services.OpeningService;
import com.springboot.scm.services.PodcastService;

@Controller
@RequestMapping("/admin")
public class AdminController {
	
	@Autowired
	private EmployeeRepo employeeRepo;
	
	@Autowired
	private EmployeeService employeeService;
	
	@Autowired
	private OpeningService openingService;
	
	@Autowired
	private ComplainService complainService;
	
	@Autowired
	private PodcastService podcastService;  
	
    @Autowired
    private PasswordEncoder passwordEncoder;
	
	@Autowired
	private ImageService imageService;


	
	@GetMapping("/login")
	public String adminLoginPage() {
		
		EmployeeDetails admin = new EmployeeDetails();
		
		String id="EMP001";
	EmployeeDetails employee=	employeeService.getByEmployeeId(id).orElse(null);
	
	if(employee==null) {
		admin.setEmployeeId(id);
		admin.setName("Admin User");
		admin.setEmail("admin@gmail.com");

		admin.setPassword(passwordEncoder.encode("Admin@123"));

		admin.setRole("ROLE_ADMIN");
		admin.setEnabled(true);

//		employeeService.saveEmployeeDetails(admin);
		employeeRepo.save(admin);
	
	}
	
		return"employeeFile/login";
	}

	@GetMapping("/dashboard")
	public String adminDashboardPage(Model model) {
		
		List<EmployeeDetails> employee=employeeService.getAll();
		
		model.addAttribute("employee",employee);
		
		return"admin/dashboard";
	}
	
	@RequestMapping("/employees")
	public String listEmployees(Model model) {
		
		List<EmployeeDetails> employee=employeeService.getAll();
		
		model.addAttribute("employee",employee);
		
		return"admin/employeeList";
		
	}
	
	

// Activate / deactivate employee
@RequestMapping("/employees/{id}/toggle-status")
public String toggleEmployeeStatus(
        @PathVariable("id") String employeeId,
        RedirectAttributes redirectAttributes) {

    EmployeeDetails employee = employeeService
            .getByEmployeeId(employeeId)
            .orElseThrow(() ->
                new IllegalArgumentException("Employee not found"));

    // Toggle employee status
    employee.setEnabled(!employee.isEnabled());

    // If employee is inactive, automatically deactivate ID card
    if (!employee.isEnabled()) {
        employee.setIdCard(false);
    }
    else {
    	employee.setIdCard(true);
    }

    employeeService.updateEmployeeDetails(employee);

    redirectAttributes.addFlashAttribute(
        "successMessage",
        employee.isEnabled()
            ? "Employee activated successfully."
            : "Employee deactivated successfully. ID card issuance has been deactivated."
    );

    return "redirect:/admin/employees";
}


// Issue / revoke employee ID card
@RequestMapping("/employees/{id}/toggle-id-card")
public String toggleIdCard(
        @PathVariable("id") String employeeId,
        RedirectAttributes redirectAttributes) {

    EmployeeDetails employee = employeeService
            .getByEmployeeId(employeeId)
            .orElseThrow(() ->
                new IllegalArgumentException("Employee not found"));

    // Do not issue an ID card to an inactive employee
    if (!employee.isEnabled()) {
        employee.setIdCard(false);
        employeeService.updateEmployeeDetails(employee);

        redirectAttributes.addFlashAttribute(
            "errorMessage",
            "Cannot issue an ID card to an inactive employee."
        );

        return "redirect:/admin/employees";
    }

    // Toggle ID card status
    employee.setIdCard(!employee.isIdCard());

    employeeService.updateEmployeeDetails(employee);

    redirectAttributes.addFlashAttribute(
        "successMessage",
        employee.isIdCard()
            ? "Employee ID card issued successfully."
            : "Employee ID card issuance revoked."
    );

    return "redirect:/admin/employees";
}


}
