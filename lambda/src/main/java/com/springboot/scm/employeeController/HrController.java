package com.springboot.scm.employeeController;

import java.io.IOException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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

import com.springboot.scm.employeeEntities.EmployeeDetails;
import com.springboot.scm.employeeServices.EmployeeService;
import com.springboot.scm.entities.Complain;
import com.springboot.scm.entities.Interview;
import com.springboot.scm.entities.Opening;
import com.springboot.scm.entities.Podcast;
import com.springboot.scm.entities.Advertisements;
import com.springboot.scm.entities.ClientContact;
import com.springboot.scm.forms.ComplainForm;
import com.springboot.scm.forms.EmployeeSearchForm;
import com.springboot.scm.forms.OpeningForm;
import com.springboot.scm.forms.OurAimsForm;
import com.springboot.scm.forms.PodcastForm;
import com.springboot.scm.forms.AdvertisementsForm;
import com.springboot.scm.forms.ClientContactForm;
import com.springboot.scm.helpers.AppConstants;
import com.springboot.scm.helpers.Message;
import com.springboot.scm.helpers.MessageType;
import com.springboot.scm.helpers.ResourceNotFoundException;
import com.springboot.scm.helpers.UserAlreadyExistsException;
import com.springboot.scm.services.ComplainService;
import com.springboot.scm.services.ImageService;
import com.springboot.scm.services.InterviewService;
import com.springboot.scm.services.OpeningService;
import com.springboot.scm.services.OurAimsService;
import com.springboot.scm.services.PodcastService;
import com.springboot.scm.services.AdvertisementsService;
import com.springboot.scm.services.ClientContactService;
import com.springboot.scm.validator.CreateGroup;
import com.springboot.scm.validator.UpdateGroup;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import com.springboot.scm.employeeRepositories.EmployeeRepo;
import com.springboot.scm.forms.EmployeeForm;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequestMapping("/hr")
public class HrController {
	
	@Autowired
	private EmployeeService employeeService;
	
	@Autowired
	private ImageService imageService;
	
	@Autowired
	private EmployeeRepo employeeRepo;

	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private OpeningService openingService;
	
	@Autowired
    private  InterviewService interviewService;
	
	@Autowired
	private ImageService cloudinaryService;
	
	
	@Autowired
	private ComplainService complainService;
	
	@Autowired
	private PodcastService podcastService;
	
	@Autowired
	private ClientContactService clientContactService;
	
	@Autowired
	private OurAimsService ourAimsService;
	
	Page<EmployeeDetails> employeePage;
	
	
	
@GetMapping("/dashboard")
public String hrDashboard(Model model) {

    final String ADMIN_ROLE = "ROLE_ADMIN";

    // Employee statistics
    List<Interview> interviews = interviewService.getAllInterviews();
    long totalInterviews = interviews.size();
    
    long totalEmployees =
            employeeRepo.countNonAdminEmployees(ADMIN_ROLE);

    long activeEmployees =
            employeeRepo.countActiveNonAdminEmployees(ADMIN_ROLE);

    long inactiveEmployees =
            employeeRepo.countInactiveNonAdminEmployees(ADMIN_ROLE);

    long idCardEnabled =
            employeeRepo.countActiveEmployeesWithIdCard(ADMIN_ROLE);

    long idCardDisabled =
            employeeRepo.countActiveEmployeesWithoutIdCard(ADMIN_ROLE);

    // Role-wise statistics
    List<EmployeeRepo.RoleCount> roleCounts =
            employeeRepo.getEmployeeCountByRole(ADMIN_ROLE);

    List<Map<String, Object>> roleStatistics = new ArrayList<>();

    for (EmployeeRepo.RoleCount roleCount : roleCounts) {

        Map<String, Object> data = new HashMap<>();

        data.put("role", roleCount.getRole());
        data.put("total", roleCount.getTotal());

        double percentage = totalEmployees == 0
                ? 0
                : (roleCount.getTotal() * 100.0) / totalEmployees;

        data.put("percentage", percentage);

        roleStatistics.add(data);
    }

    // Recently joined employees (latest 5)
    List<EmployeeDetails> recentEmployees =
            employeeRepo.findRecentJoinedEmployees(
                    ADMIN_ROLE,
                    PageRequest.of(0, 5)
            );

    // Job openings
    List<Opening> openings = openingService.getAllOpening();

    if (openings == null) {
        openings = new ArrayList<>();
    }

    // Send data to Thymeleaf
    model.addAttribute("totalEmployees", totalEmployees);
    model.addAttribute("activeEmployees", activeEmployees);
    model.addAttribute("inactiveEmployees", inactiveEmployees);

    model.addAttribute("idCardEnabled", idCardEnabled);
    model.addAttribute("idCardDisabled", idCardDisabled);

    model.addAttribute("roleStatistics", roleStatistics);
    model.addAttribute("recentEmployees", recentEmployees);

    model.addAttribute("openingPage", openings);
    model.addAttribute("openingCount", openings.size());
    model.addAttribute("totalInterviews", totalInterviews);

    return "hr/dashboard";
}	

	// Open register page
    @RequestMapping("/signup")
    public String employeesignup(Model model) {
        EmployeeForm employeeForm = new EmployeeForm();

        model.addAttribute("employee", employeeForm);


        return "hr/employeeRegister";
    }

	
    // Register employee
    private String uploadEmployeeFile(MultipartFile file, String publicId) {

        if (file == null || file.isEmpty()) {
            return null;
        }

        String fileUrl = imageService.uploadFile(file, publicId);

        if (fileUrl == null || fileUrl.isBlank()) {
            throw new IllegalStateException(
                    "Cloudinary upload failed for file: " + publicId
            );
        }

        return fileUrl;
    }  
 
    
    @RequestMapping(
            value = "/do-employeeRegister",
            method = RequestMethod.POST
    )
    public String processEmployeeRegister(
    		@Validated(CreateGroup.class)
    		@ModelAttribute("employee") EmployeeForm employeeForm,
            BindingResult bindingResult,
            HttpSession session,
            Model model
    ) {

        // Validation
        if (bindingResult.hasErrors()) {
			session.setAttribute("message",Message.builder()
					.content("Please correct the following errors")
					.type(MessageType.red)
					.build());

            return "hr/employeeRegister";
        }

        EmployeeDetails employeeDetails = new EmployeeDetails();

        String filename = UUID.randomUUID().toString();

        // Upload files safely
        String profileUrl = null;
        String panUrl = null;
        String accountUrl = null;
        String adharUrl = null;
        String degreeUrl = null; 
        String experienceLetterUrl = null;



try {

    // Profile picture
    if (employeeForm.getProfilePic() != null
            && !employeeForm.getProfilePic().isEmpty()) {

        String publicId = "profile_" + filename;

        employeeDetails.setProfilePic(
                uploadEmployeeFile(employeeForm.getProfilePic(), publicId)
        );

        employeeDetails.setProCloudinaryId(publicId);
    }

    // PAN
    if (employeeForm.getPanPic() != null
            && !employeeForm.getPanPic().isEmpty()) {

        String publicId = "pan_" + filename;

        employeeDetails.setPanPic(
                uploadEmployeeFile(employeeForm.getPanPic(), publicId)
        );

        employeeDetails.setPanCloudinaryId(publicId);
    }

    // Bank account
    if (employeeForm.getBankAccountPic() != null
            && !employeeForm.getBankAccountPic().isEmpty()) {

        String publicId = "bank_" + filename;

        employeeDetails.setBankAccountPic(
                uploadEmployeeFile(employeeForm.getBankAccountPic(), publicId)
        );

        employeeDetails.setBanCloudinaryId(publicId);
    }

    // Aadhaar PDF
    if (employeeForm.getAdharPdf() != null
            && !employeeForm.getAdharPdf().isEmpty()) {

        String publicId = "adhar_" + filename;

        employeeDetails.setAdharPdf(
                uploadEmployeeFile(employeeForm.getAdharPdf(), publicId)
        );

        employeeDetails.setAdhCloudinaryId(publicId);
    }

    // Degree PDF
    if (employeeForm.getDegreePdf() != null
            && !employeeForm.getDegreePdf().isEmpty()) {

        String publicId = "degree_" + filename;

        employeeDetails.setDegreePdf(
                uploadEmployeeFile(employeeForm.getDegreePdf(), publicId)
        );

        employeeDetails.setDegCloudinaryId(publicId);
    }

    // Experience letter PDF
    if (employeeForm.getExperienceLetterPdf() != null
            && !employeeForm.getExperienceLetterPdf().isEmpty()) {

        String publicId = "experience_" + filename;

        employeeDetails.setExperienceLetterPdf(
                uploadEmployeeFile(employeeForm.getExperienceLetterPdf(), publicId)
        );

        employeeDetails.setExpCloudinaryId(publicId);
    }

    // Basic details
    employeeDetails.setName(employeeForm.getName());
    employeeDetails.setEmail(employeeForm.getEmail());
    employeeDetails.setPassword(employeeForm.getPassword());
    employeeDetails.setPhoneNumber(employeeForm.getPhoneNumber());
    employeeDetails.setJoiningDate(employeeForm.getJoiningDate());
    employeeDetails.setRole(employeeForm.getRole());
    
    employeeDetails.setState(employeeForm.getState());
    employeeDetails.setDistrict(employeeForm.getDistrict());
    employeeDetails.setArea(employeeForm.getArea());
    
    EmployeeDetails savedEmployee =
            employeeService.saveEmployeeDetails(employeeDetails);

    session.setAttribute("message",
            Message.builder()
                    .content("Registration Successful")
                    .type(MessageType.green)
                    .build());

    return "redirect:/hr/employeeList";

} catch (UserAlreadyExistsException e) {

    model.addAttribute("employee", employeeForm);
    model.addAttribute("error", e.getMessage());

    return "hr/employeeRegister";

    
    
} catch (Exception e) {

    model.addAttribute("employee", employeeForm);
    model.addAttribute("error", "Employee registration failed: " + e.getMessage());

    return "hr/employeeRegister";
}
        
    }
    
    @GetMapping("/update_employee/{employeeId}")
    public String updateEmployeeDetails(@PathVariable("employeeId") String employeeId,
    									Model model
    		
    		
    		) {
    	
    	EmployeeForm employeeForm=new EmployeeForm();
    	
    	EmployeeDetails employee =
    			employeeService.getByEmployeeId(employeeId)
    	        .orElseThrow(() -> new RuntimeException("Employee not found"));
    	
    
    	
    	employeeForm.setName(employee.getName());
    	employeeForm.setEmail(employee.getEmail());
    	employeeForm.setPhoneNumber(employee.getPhoneNumber());

    	
    	employeeForm.setRole(employee.getRole());
    	employeeForm.setJoiningDate(employee.getJoiningDate());
    	
        employeeForm.setState(employee.getState());
        employeeForm.setDistrict(employee.getDistrict());
        employeeForm.setArea(employee.getArea());
    	
    	model.addAttribute("employee",employeeForm);
    	model.addAttribute("employeeId",employeeId);
    	
    	
				return"hr/employeeUpdate" ;
    	
    }
    
	@RequestMapping(value = "/update/{employeeId}", method = RequestMethod.POST)
	public String updateEmployeedetails(
			@Validated(UpdateGroup.class) @ModelAttribute("employee") EmployeeForm employeeForm,
			BindingResult bindingResult, @PathVariable("employeeId") String employeeId, HttpSession session,
			Model model) throws IOException {
		// Validation
		if (bindingResult.hasErrors()) {
			session.setAttribute("message",
					Message.builder().content("Please correct the following errors").type(MessageType.red).build());

			return "hr/employeeUpdate";
		}

		// cloudinaryId
		String filename = UUID.randomUUID().toString();
		String proCloudinaryId = "profile_" + filename;
		String panCloudinaryId = "pan_" + filename;
		String banCloudinaryId = "bank_" + filename;
		String adhCloudinaryId = "adhar_" + filename;
		String degCloudinaryId = "degree_" + filename;
		String expCloudinaryId = "experience_" + filename;

		// Fetch existing employee from DB
		EmployeeDetails employeeDetails = employeeService.getByEmployeeId(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found"));

		// Find all file cloudinaryId
		// MediaType IMAGE
		String pro = employeeDetails.getProCloudinaryId();
		String pan = employeeDetails.getPanCloudinaryId();
		String ban = employeeDetails.getBanCloudinaryId();

		// MediaType PDF
		String adh = employeeDetails.getAdhCloudinaryId();
		String deg = employeeDetails.getDegCloudinaryId();
		String exp = employeeDetails.getExpCloudinaryId();

		// Set basic details
		employeeDetails.setEmployeeId(employeeId);
		employeeDetails.setName(employeeForm.getName());
		employeeDetails.setEmail(employeeForm.getEmail());
		
	    employeeDetails.setState(employeeForm.getState());
	    employeeDetails.setDistrict(employeeForm.getDistrict());
	    employeeDetails.setArea(employeeForm.getArea());

		employeeDetails.setPhoneNumber(employeeForm.getPhoneNumber());

		employeeDetails.setRole(employeeForm.getRole());

		if (employeeForm.getPassword() != null && !employeeForm.getPassword().trim().isEmpty()) {

			employeeDetails.setPassword(passwordEncoder.encode(employeeForm.getPassword()));

		}

		if (employeeForm.getJoiningDate() != null) {
			employeeDetails.setJoiningDate(employeeForm.getJoiningDate());
		}

		// Profile Picture
if (employeeForm.getProfilePic() != null
        && !employeeForm.getProfilePic().isEmpty()) {
		
    String profileUrl =
    		uploadEmployeeFile(
                    employeeForm.getProfilePic(),
                    proCloudinaryId
            );

    employeeDetails.setProfilePic(profileUrl);
    employeeDetails.setProCloudinaryId(proCloudinaryId);

    if (pro != null && !pro.trim().isEmpty()) {
        
        try {
            imageService.deleteCloudinaryFile(pro, "IMAGE");
        } catch (IOException e) {
            System.err.println("Old profile image deletion failed: " + e.getMessage());
        }
    }


}
		// PAN
if (employeeForm.getPanPic() != null
        && !employeeForm.getPanPic().isEmpty()) {
	
    String panUrl =
            uploadEmployeeFile(
                    employeeForm.getPanPic(),
                    panCloudinaryId
            );

    employeeDetails.setPanPic(panUrl);
    employeeDetails.setPanCloudinaryId(panCloudinaryId);
    

    if (pan != null && !pan.trim().isEmpty()) {
        imageService.deleteCloudinaryFile(pan, "image");
    }


}
		// Bank Account Pic
if (employeeForm.getBankAccountPic() != null
        && !employeeForm.getBankAccountPic().isEmpty()) {
	
    String accountUrl =
            uploadEmployeeFile(
                    employeeForm.getBankAccountPic(),
                    banCloudinaryId
            );

    employeeDetails.setBankAccountPic(accountUrl);
    employeeDetails.setBanCloudinaryId(banCloudinaryId);

    if (ban != null && !ban.trim().isEmpty()) {
        imageService.deleteCloudinaryFile(ban, "image");
    }


}
		// Aadhaar PDF
if (employeeForm.getAdharPdf() != null
        && !employeeForm.getAdharPdf().isEmpty()) {
	

    String adharUrl =
            uploadEmployeeFile(
                    employeeForm.getAdharPdf(),
                    adhCloudinaryId
            );

    employeeDetails.setAdharPdf(adharUrl);
    employeeDetails.setAdhCloudinaryId(adhCloudinaryId);

    if (adh != null && !adh.trim().isEmpty()) {
        imageService.deleteCloudinaryFile(adh, "PDF");
    }

}
		// Degree PDF
if (employeeForm.getDegreePdf() != null
        && !employeeForm.getDegreePdf().isEmpty()) {

    String degreeUrl =
            uploadEmployeeFile(
                    employeeForm.getDegreePdf(),
                    degCloudinaryId
            );

    employeeDetails.setDegreePdf(degreeUrl);
    employeeDetails.setDegCloudinaryId(degCloudinaryId);
	
    if (deg != null && !deg.trim().isEmpty()) {
        imageService.deleteCloudinaryFile(deg, "PDF");
    }


}
		// Experience Letter (Optional)
if (employeeForm.getExperienceLetterPdf() != null
        && !employeeForm.getExperienceLetterPdf().isEmpty()) {
	
	
    String experienceLetterUrl =
            uploadEmployeeFile(
                    employeeForm.getExperienceLetterPdf(),
                    expCloudinaryId
            );

    employeeDetails.setExperienceLetterPdf(experienceLetterUrl);
    employeeDetails.setExpCloudinaryId(expCloudinaryId);

    if (exp != null && !exp.trim().isEmpty()) {
        imageService.deleteCloudinaryFile(exp, "PDF");
    }


}
		try {

			EmployeeDetails savedEmployee = employeeService.updateEmployeeDetails(employeeDetails);

			Message message = Message.builder().content("Updated Successfully").type(MessageType.green).build();

			session.setAttribute("message", message);

			return "redirect:/hr/employeeList";

		} catch (UserAlreadyExistsException e) {

			model.addAttribute("employee", employeeForm);
			model.addAttribute("error", e.getMessage());
			model.addAttribute("employeeId", employeeId);

			return "hr/employeeUpdate";
		}
	}
   
    @GetMapping("/view_employee/{employeeId}")
    public String getEmployeeWithId(@PathVariable("employeeId") String employeeId,Model model) {
    	EmployeeDetails employee =
    			employeeService.getByEmployeeId(employeeId)
    	        .orElseThrow(() -> new RuntimeException("Employee not found"));
    	model.addAttribute("employee", employee);
    	
    	return "hr/employees";
    	
    }
	
	@RequestMapping("/employeeList")
	public String totalEmployee(@RequestParam(value="page",defaultValue="0") int page,
	@RequestParam(value="size",defaultValue=AppConstants.PAGE_SIZE) int size,
	@RequestParam(value="sortBy",defaultValue="name") String sortBy,
	@RequestParam(value="direction",defaultValue="asc") String direction,
			
			
			Model model) {
	   
	   EmployeeSearchForm employeeSearchForm=new EmployeeSearchForm();
	  
	   employeePage=  employeeService.getAll(size,page,sortBy,direction);
		if (employeePage == null) {
		    employeePage = Page.empty();
		}
		
		 if (page < 0) {
		        page = 0;
		    }
	
	 model.addAttribute("employeeSearchForm",employeeSearchForm);
	 model.addAttribute("pageSize",AppConstants.PAGE_SIZE);
	model.addAttribute("employeePage", employeePage);	
    List<EmployeeDetails> employee=	employeeService.getAll();	   
	model.addAttribute("employee",employee);	   
	return "hr/employees";
		    }

	@PostMapping("/{employeeId}/toggle-status")
    public String toggleEmployeeStatus(
	           @PathVariable String employeeId,
	           HttpSession session) {

	       EmployeeDetails employee = employeeService.getByEmployeeId(employeeId)
	               .orElseThrow(() -> new RuntimeException("Employee not found"));

	       employee.setEnabled(!employee.isEnabled());

	       if (!employee.isEnabled()) {
	           employee.setIdCard(false);
	       }

	       employeeService.updateEmployeeDetails(employee);

	       session.setAttribute("message",
	               Message.builder()
	                       .content(employee.isEnabled()
	                               ? "Employee activated successfully"
	                               : "Employee deactivated successfully")
	                       .type(MessageType.green)
	                       .build());

	       return "redirect:/hr/employeeList";
	   }   
	
	@PostMapping("/{employeeId}/toggle-id-card")
	public String toggleEmployeeIdCard(
	        @PathVariable String employeeId,
	        HttpSession session) {

	    EmployeeDetails employee = employeeService.getByEmployeeId(employeeId)
	            .orElseThrow(() -> new RuntimeException("Employee not found"));

	    // Do not allow ID-card access for inactive employees
	    if (!employee.isEnabled()) {
	        employee.setIdCard(false);
	        employeeService.updateEmployeeDetails(employee);

	        session.setAttribute("message",
	                Message.builder()
	                        .content("Activate the employee before enabling ID-card access.")
	                        .type(MessageType.red)
	                        .build());

	        return "redirect:/hr/employeeList";
	    }

	    // Toggle ID-card access
	    employee.setIdCard(!employee.isIdCard());

	    employeeService.updateEmployeeDetails(employee);

	    session.setAttribute("message",
	            Message.builder()
	                    .content(employee.isIdCard()
	                            ? "ID-card access enabled successfully."
	                            : "ID-card access disabled successfully.")
	                    .type(MessageType.green)
	                    .build());

	    return "redirect:/hr/employeeList";
	}
    
    @PostMapping("/delete/{employeeId}")
    public String deleteEmployee(
            @PathVariable("employeeId") String employeeId,
            HttpSession session,
            Model model
    ) {
    	
    	
		// Fetch existing employee from DB
		EmployeeDetails employeeDetails = employeeService.getByEmployeeId(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found"));
		
		if (employeeDetails.isEnabled()) {
		    session.setAttribute("message",
		            Message.builder()
		                    .content("Please deactivate the employee before deleting.")
		                    .type(MessageType.red)
		                    .build());

		    return "redirect:/hr/employeeList";
		}
		
		//Find all file cloudinaryId
		//MediaType IMAGE
		String pro=employeeDetails.getProCloudinaryId();
		String pan=employeeDetails.getPanCloudinaryId();
		String ban=employeeDetails.getBanCloudinaryId();
		
		//MediaType PDF
		String adh=employeeDetails.getAdhCloudinaryId();
		String deg=employeeDetails.getDegCloudinaryId();
		String exp=employeeDetails.getExpCloudinaryId();
try{
		imageService.deleteCloudinaryFile(pro, "IMAGE");
		imageService.deleteCloudinaryFile(pan, "IMAGE");
		imageService.deleteCloudinaryFile(ban, "IMAGE");

		imageService.deleteCloudinaryFile(adh, "PDF");
		imageService.deleteCloudinaryFile(deg, "PDF");
		imageService.deleteCloudinaryFile(exp, "PDF");
		
		
        employeeService.deleteEmployeeDetails(employeeId);
        
        session.setAttribute("message",
                Message.builder()
                        .content("Employee Deleted Successfully")
                        .type(MessageType.green)
                        .build());

        return "redirect:/hr/employeeList"; // or employee list page
        
}catch(Exception e) {
	model.addAttribute("error", e.getMessage());
	return "redirect:/hr/employeeList";
}

    }
  	   
	// All openings
    @GetMapping("/viewOpening")
    public String viewOpening(Model model) {

        model.addAttribute("openingPage", openingService.getAllOpening());

        return "hr/view_opening";
    }
   
    @RequestMapping(value = "/openings/save", method = RequestMethod.POST)
	public String processNewOpening(
        @Validated(CreateGroup.class)
        @ModelAttribute OpeningForm openingForm,
        BindingResult bindingResult,
        HttpSession session,
        Model model) {

    if (bindingResult.hasErrors()) {
        model.addAttribute("openingForm", openingForm);

        session.setAttribute("message", Message.builder()
                .content("Please correct the following errors")
                .type(MessageType.red)
                .build());

        return "hr/add_opening";
    }

    Opening opening = new Opening();

    opening.setRole(openingForm.getRole());
    opening.setDepartment(openingForm.getDepartment());
    opening.setLink(openingForm.getLink());
    opening.setVacancies(openingForm.getVacancies());
    opening.setLocation(openingForm.getLocation());
    opening.setMinExperienceYears(openingForm.getMinExperienceYears());
    opening.setMaxExperienceYears(openingForm.getMaxExperienceYears());
    opening.setMinSalary(openingForm.getMinSalary());
    opening.setMaxSalary(openingForm.getMaxSalary());
    opening.setStartDate(openingForm.getStartDate());
    opening.setEndDate(openingForm.getEndDate());
    opening.setAbout(openingForm.getAbout());

    try {
        openingService.saveOpening(opening);

        session.setAttribute("message", Message.builder()
                .content("Opening Added Successfully")
                .type(MessageType.green)
                .build());

        return "redirect:/hr/viewOpening";

    } catch (Exception e) {

        model.addAttribute("openingForm", openingForm);
        model.addAttribute("error", e.getMessage());

        return "hr/add_opening";
    }
}
	
	@RequestMapping("opening")
	public String addNewOpening(Model model) {
		
		OpeningForm openingForm= new OpeningForm();
		
		model.addAttribute("openingForm", openingForm);
	
	return"hr/add_opening";
	}
	@RequestMapping("/opening/delete/{id}")
	public String deleteOpening( @PathVariable String id,HttpSession session) {
		
		openingService.deleteOpening(id);
		
		session.setAttribute("message", Message.builder()
	.content("Opening Deleted Successfully")
	    .type(MessageType.green)
	    .build());
	
	return "redirect:/hr/viewOpening"; // or employee list page
		
	}
	
	@GetMapping("/opening/update/{id}")
	public String updateOpening(Model model, @PathVariable String id) {

    Opening opening = openingService.getById(id)
            .orElseThrow(() -> new RuntimeException("Opening Not Found"));

    OpeningForm openingForm = new OpeningForm();

    openingForm.setRole(opening.getRole());
    openingForm.setDepartment(opening.getDepartment());
    openingForm.setLink(opening.getLink());
    openingForm.setVacancies(opening.getVacancies());
    openingForm.setLocation(opening.getLocation());
    openingForm.setMinExperienceYears(opening.getMinExperienceYears());
    openingForm.setMaxExperienceYears(opening.getMaxExperienceYears());
    openingForm.setMinSalary(opening.getMinSalary());
    openingForm.setMaxSalary(opening.getMaxSalary());
    openingForm.setStartDate(opening.getStartDate());
    openingForm.setEndDate(opening.getEndDate());
    openingForm.setAbout(opening.getAbout());

    model.addAttribute("openingForm", openingForm);
    model.addAttribute("id", id);

    return "hr/update_opening";
}

@RequestMapping(value = "/update_openings/{id}", method = RequestMethod.POST)
	public String updateOpening(
        @Valid @ModelAttribute OpeningForm openingForm,
        BindingResult bindingResult,
        HttpSession session,
        @PathVariable String id,
        Model model) {

    if (bindingResult.hasErrors()) {

        model.addAttribute("openingForm", openingForm);
        model.addAttribute("id", id);

        session.setAttribute("message", Message.builder()
                .content("Please correct the following errors")
                .type(MessageType.red)
                .build());

        return "hr/update_opening";
    }

    Opening opening = openingService.getById(id)
            .orElseThrow(() -> new RuntimeException("Opening Not Found"));

    opening.setRole(openingForm.getRole());
    opening.setDepartment(openingForm.getDepartment());
    opening.setLink(openingForm.getLink());
    opening.setVacancies(openingForm.getVacancies());
    opening.setLocation(openingForm.getLocation());
    opening.setMinExperienceYears(openingForm.getMinExperienceYears());
    opening.setMaxExperienceYears(openingForm.getMaxExperienceYears());
    opening.setMinSalary(openingForm.getMinSalary());
    opening.setMaxSalary(openingForm.getMaxSalary());
    opening.setStartDate(openingForm.getStartDate());
    opening.setEndDate(openingForm.getEndDate());
    opening.setAbout(openingForm.getAbout());

    try {
        openingService.updateOpening(opening);

        session.setAttribute("message", Message.builder()
                .content("Opening Updated Successfully")
                .type(MessageType.green)
                .build());

        return "redirect:/hr/viewOpening";

    } catch (Exception e) {

        model.addAttribute("openingForm", openingForm);
        model.addAttribute("id", id);
        model.addAttribute("error", e.getMessage());

        return "hr/update_opening";
    }
}

// Public Complain method

	@RequestMapping("/complainLinks/save")
	public String saveComplain(Model model) {
		
		ComplainForm complainForm=new ComplainForm();
		
		model.addAttribute("complainForm",complainForm);
	
	List<Complain>complain=complainService.getAllComplain();
	
	model.addAttribute("complainPage",complain);
	
	return"hr/complain_form";
	}
	
	@PostMapping(value="/complainLinks/add")
	public String processComplain(
			@Valid
			@ModelAttribute ComplainForm complainForm,
	        BindingResult bindingResult,
	        HttpSession session,
	        Model model) {
		
	if(bindingResult.hasErrors()) {
			
			session.setAttribute("message", Message.builder()
	.content("Correct folowing errors")
			.type(MessageType.red)
			.build());
	List<Complain>complain1=complainService.getAllComplain();
	
	model.addAttribute("complainPage",complain1);
	return"hr/complain_form";
		}
		
	Complain complain =new Complain();
	
	String id=UUID.randomUUID().toString();
	
	complain.setComplainId(id);
	
	complain.setTitle(complainForm.getTitle());
	complain.setComplainUrl(complainForm.getComplainUrl());
	complain.setComplainResultUrl(complainForm.getComplainResultUrl());
			try {
				
				complainService.saveCmplainFormUrl(complain);
				
				Message message=Message.builder()
						.content("Slide submited successfully")
			.type(MessageType.green)
			.build();
	
	session.setAttribute("message",message);
	
	return"redirect:/hr/complainLinks/save";
		
	}catch(Exception e) {
		e.getStackTrace();
		model.addAttribute("error",e.getMessage());
	
	model.addAttribute("complainForm",complainForm);
	
	return"hr/complain_form";
			}
	}
	
	@RequestMapping("/complainLinks/delete/{complainId}")
	public String viewComplainLinks(@PathVariable String complainId,
			                          HttpSession session) {
		try {
			
			complainService.deleteComplainFormUrl(complainId);
			session.setAttribute("message", Message.builder()
	.content(" Form link Deleted Successfully")
			    .type(MessageType.green)
			    .build());
		
	}catch(Exception e) {
		e.getStackTrace();
	}
	
	return "redirect:/hr/complainLinks/save";
	}

	@RequestMapping("/podcast/save")
	public String savePodcast(Model model) {
		PodcastForm podcastForm=new PodcastForm();
		model.addAttribute("podcastForm",podcastForm);
		
		return "hr/addPodcast";
		
	}
	
	
	
	
//	@RequestMapping(value="/podcast/add",method=RequestMethod.POST)
//	public String processPodcast(@Valid
//								@ModelAttribute PodcastForm podcastForm,
//								BindingResult bindingResult,
//								HttpSession session,
//								Model model) {
//		
//	    // Validation
//	if (bindingResult.hasErrors()) {
//		session.setAttribute("message",Message.builder()
//	.content("Please correct the following errors")
//			.type(MessageType.red)
//			.build());
//	
//	return "hr/addPodcast";
//	}
//	
//	Podcast podcast=new Podcast();
//	
//	podcast.setEnable("1");
//	podcast.setHostName(podcastForm.getHostName());
//	podcast.setGuestName(podcastForm.getGuestName());
//	podcast.setDate(podcastForm.getDate());
//	podcast.setTime(podcastForm.getTime());
//	podcast.setDuration(podcastForm.getDuration());
//	podcast.setRemark(podcastForm.getRemark());
//	podcast.setPodcastUrl(podcastForm.getPodcastUrl());
//	
//	try {
//		podcastService.savePodcast(podcast);
//		Message message = Message.builder()
//		        .content("Podcast Added Successfully")
//		        .type(MessageType.green)
//		        .build();
//		
//		session.setAttribute("message", message);
//		
//		
//		return "redirect:/hr/podcast/view";
//	}catch(Exception e) {
//		
//		model.addAttribute("podcastForm",podcastForm);
//		model.addAttribute("error",e.getMessage());
//		return "hr/addPodcast";
//	}
//	
//	}
//	
//	@RequestMapping("/podcast/view")
//	public String podcastForView(@RequestParam(defaultValue="") String keyword,
//										@RequestParam(value = "date", required = false) String dateParam,
//										@RequestParam(value="page",defaultValue="0") int page,
//										@RequestParam(value="size",defaultValue="10") int size,
//										@RequestParam(value="sortBy",defaultValue="date") String sortBy,
//										@RequestParam(value="direction",defaultValue="desc") String direction,
//										Model model) {
//		
//		Page<Podcast> 	podcast=podcastService.getAllPodcast(size,page,sortBy,direction);
//		
//		var search = keyword == null ? "" : keyword.trim().toLowerCase();
//		
//		 if (page < 0) {
//		        page = 0;
//		    }
//	
//		if(podcast==null) {
//			podcast=Page.empty();
//		}
//	   
//		//Search by fields
//	
//	    Date date = null;
//	
//	    if (dateParam != null && !dateParam.isBlank()) {
//	        date = Date.valueOf(dateParam);
//	    }
//	    
//		if(keyword==null || keyword.isBlank()) {
//			model.addAttribute("podcast",podcast);
//		}
//		
//		else {
//			Page<Podcast> 	 searchPodcast=podcastService.searchByFieldsName(search, search, date, search, page, size, sortBy, direction);
//			model.addAttribute("podcast",searchPodcast);
//			
//		}
//		model.addAttribute("pageSize","10");
//		return"hr/viewPodcast";
//	}
//	
//	
//	@RequestMapping("/podcast/delete/{id}")
//	public String deletePodcast(@PathVariable Long id,HttpSession session,Model model) {
//		
//		podcastService.deletePodcast(id);
//		session.setAttribute("message", Message.builder()
//				.content(" Podcast Deleted Successfully")
//						    .type(MessageType.green)
//						    .build());
//		
//		return "redirect:/hr/podcast/view";
//	}
//	
//	@RequestMapping("podcast/update/{id}")
//	public String updatePodcast(@PathVariable Long id,Model model) {
//		PodcastForm podcastForm=new PodcastForm();
//		
//		Podcast podcast=podcastService.getById(id).orElseThrow(()->new RuntimeException("Podcast not found"));
//		podcastForm.setHostName(podcast.getHostName());
//		podcastForm.setGuestName(podcast.getGuestName());
//		podcastForm.setDate(podcast.getDate());
//		podcastForm.setTime(podcast.getTime());
//		podcastForm.setDuration(podcast.getDuration());
//		podcastForm.setRemark(podcast.getRemark());
//		podcastForm.setPodcastUrl(podcast.getPodcastUrl());
//		
//		model.addAttribute("id", id);
//		model.addAttribute("podcastForm", podcastForm);
//		
//		
//		return"hr/updatePodcast";
//	}
//	
//	@RequestMapping(value="/podcast/update/{id}",method=RequestMethod.POST)
//	public String processUpdatePodcast(@Valid 
//									   @ModelAttribute PodcastForm podcastForm,
//									   BindingResult bindingResult,HttpSession session,
//									   @PathVariable Long id,
//									   Model model) {
//		
//	// Validation
//	if (bindingResult.hasErrors()) {
//		session.setAttribute("message",Message.builder()
//	.content("Please correct the following errors")
//			.type(MessageType.red)
//			.build());
//	
//	return "hr/updatePodcast";
//	}
//		
//	Podcast podcast=podcastService.getById(id).orElseThrow(()-> new RuntimeException("Podcast not found"));
//	podcast.setHostName(podcastForm.getHostName());
//	podcast.setGuestName(podcastForm.getGuestName());
//	podcast.setDate(podcastForm.getDate());
//	podcast.setTime(podcastForm.getTime());
//	podcast.setDuration(podcastForm.getDuration());
//	podcast.setRemark(podcastForm.getRemark());
//	podcast.setPodcastUrl(podcastForm.getPodcastUrl());
//	
//	try {
//		    podcastService.updatePodcast(podcast);
//		    Message message = Message.builder()
//		            .content("Updated Successfully")
//		        .type(MessageType.green)
//		        .build();
//		
//		session.setAttribute("message", message);
//		
//		return "redirect:/hr/podcast/view";
//		    
//	}catch(Exception e) {
//		model.addAttribute("podcastForm",podcastForm);
//		model.addAttribute("error",e.getMessage());
//		
//		return"hr/updatePodcast";
//	}
//	
//	}

	
	
	
	
}
