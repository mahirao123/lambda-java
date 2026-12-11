package com.springboot.scm.employeeController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.springboot.scm.entities.ClientContact;
import com.springboot.scm.services.ClientContactService;

@Controller
@RequestMapping("/customercare")
public class CustomerCareController {
	
	@Autowired
	private ClientContactService clientContactService;
	
   @RequestMapping("/dashboard")
    public String customerCareDashboaed() {
    	
    	return "customer_care/dashboard";
    }
   
   @RequestMapping("/contactComplainResult")
   public String clientContactPage(Model model) {
   	
   	List<ClientContact>contact=clientContactService.getAllClientContact();
   	model.addAttribute("links",contact);
   	
   	return "customer_care/contactComplainResult";    
   }

}
