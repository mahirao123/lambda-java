package com.springboot.scm.employeeController;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.springboot.scm.entities.ClientContact;
import com.springboot.scm.entities.OurAims;
import com.springboot.scm.forms.ClientContactForm;
import com.springboot.scm.forms.OurAimsForm;
import com.springboot.scm.helpers.Message;
import com.springboot.scm.helpers.MessageType;
import com.springboot.scm.services.ClientContactService;
import com.springboot.scm.services.ImageService;
import com.springboot.scm.services.OurAimsService;
import com.springboot.scm.validator.CreateGroup;
import com.springboot.scm.validator.UpdateGroup;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
@Controller
@RequestMapping("/tech")
public class TechController {

	@Autowired
	private ImageService cloudinaryService;
	
	
	@Autowired
	private ClientContactService clientContactService;
	
	@Autowired
	private OurAimsService ourAimsService;	
	
	
	
@RequestMapping("/dashboard")	
public String dashboard() {
	
	
	return "itSupport/dashboard";
	
}

@RequestMapping("/clientContact/save")
public String saveClientContact(Model model) {
	ClientContactForm form =new ClientContactForm();
	
	model.addAttribute("clientContactForm",form);
	
	return"itSupport/clientContact";
}

@RequestMapping(value="/clientContact/add",method=RequestMethod.POST)
public String processSaveClientContact(@Valid @ModelAttribute("clientContactForm") ClientContactForm form,
		                                BindingResult bindingResult,HttpSession session,
										Model model) {
	
	
// Validation
if (bindingResult.hasErrors()) {
	session.setAttribute("message",Message.builder()
.content("Please correct the following errors")
		.type(MessageType.red)
		.build());

	return"itSupport/clientContact";
}	

ClientContact contact=new ClientContact();
String id=UUID.randomUUID().toString();
contact.setId(id);
contact.setTitle(form.getTitle());
contact.setSubject(form.getSubject());
contact.setUrl(form.getUrl());
contact.setResultUrl(form.getResultUrl());

try {
	clientContactService.saveClientContact(contact);
    Message message = Message.builder()
            .content("Add Successfully")
        .type(MessageType.green)
        .build();

session.setAttribute("message", message);

return "redirect:/tech/clientContact/view";
	
}catch(Exception e) {
	
	
	model.addAttribute("clientContactForm",form);
	model.addAttribute("error",e.getMessage());
	return "itSupport/clientContact";
}
	
}
 
@RequestMapping("/clientContact/view")
public String viewClientContacts(Model model) {

List<ClientContact> contact=clientContactService.getAllClientContact();
model.addAttribute("links",contact);

return"itSupport/viewClientContact";
}


// Open update form
@GetMapping("/clientContact/update/{id}")

public String updateClientContact(
        @PathVariable String id,
        Model model) {

    ClientContact contact = clientContactService.getByClientContactId(id).orElseThrow(()->new RuntimeException("Not Found"));
    
    ClientContactForm form=new ClientContactForm();
    form.setTitle(contact.getTitle());
    form.setSubject(contact.getSubject());
    form.setUrl(contact.getUrl());
    form.setResultUrl(contact.getResultUrl());
    
    model.addAttribute("clientContactForm", form);
    model.addAttribute("id",id);

    return "itSupport/updateClientContact";
}

@PostMapping("/clientContact/add/{id}")
public String processUpdateClientContact(@PathVariable String id,
										@ModelAttribute("clientContactForm") ClientContactForm form,
										BindingResult bindingResult,
										HttpSession session,Model model) {
	
	
// Validation
if (bindingResult.hasErrors()) {
	session.setAttribute("message",Message.builder()
.content("Please correct the following errors")
		.type(MessageType.red)
		.build());

	return"itSupport/updateClientContact";
}


ClientContact contact = clientContactService.getByClientContactId(id).orElseThrow(()->new RuntimeException("Not Found"));
contact.setTitle(form.getTitle());
contact.setSubject(form.getSubject());
contact.setUrl(form.getUrl());
contact.setResultUrl(form.getResultUrl());

try {
    clientContactService.updateClientContact(contact);
    Message message = Message.builder()
            .content("Updated Successfully")
        .type(MessageType.green)
        .build();

session.setAttribute("message", message);

return "redirect:/tech/clientContact/view";
    
}catch(Exception e) {
model.addAttribute("clientContactForm",form);
model.addAttribute("error",e.getMessage());

return"itSupport/updateClientContact";
}

}

// Delete contact
@PostMapping("/clientContact/delete/{id}")

public String deleteClientContact(
        @PathVariable String id,HttpSession session) {

    clientContactService.deleteClientContact(id);
	session.setAttribute("message", Message.builder()
			.content(" Contact Form Deleted Successfully")
					    .type(MessageType.green)
					    .build());

    return "redirect:/tech/clientContact/view";
}


@RequestMapping("/ourAims/save")
public String saveOurAims(Model model) {
	
	OurAimsForm form=new OurAimsForm();
	model.addAttribute("ourAimsForm",form);
	
	return "itSupport/ourAims";
}


@PostMapping("/ourAims/add")
public String processSaveOurAims(
		@Validated(CreateGroup.class) @ModelAttribute("ourAimsForm") OurAimsForm form,
    BindingResult bindingResult,
    HttpSession session,
    Model model) {

// VALIDATION
if (bindingResult.hasErrors()) {

    session.setAttribute("message",
            Message.builder()
                    .content("Please correct the following errors")
                    .type(MessageType.red)
                    .build());

    return "itSupport/ourAims";
}

try {

    OurAims aims = new OurAims();

    // Generate unique ID
    String fileName = UUID.randomUUID().toString();
    aims.setId(fileName);

    // Upload Media
    if (form.getOurAimsMedia() != null
            && !form.getOurAimsMedia().isEmpty()) {

        String url = cloudinaryService.uploadFile(
                form.getOurAimsMedia(), fileName);

        aims.setOurAimsUrl(url);

    } else {

        model.addAttribute("error", "Please select a media file.");
        model.addAttribute("ourAimsForm", form);

        return "itSupport/ourAims";
    }

    // Set Title
    aims.setTitle(form.getTitle());

    // Save
    ourAimsService.saveOurAims(aims);

    session.setAttribute("message",
            Message.builder()
                    .content("Our Aims added successfully.")
                    .type(MessageType.green)
                    .build());

    return "redirect:/tech/ourAims/view";

} catch (Exception e) {

    e.printStackTrace();

    model.addAttribute("ourAimsForm", form);
    model.addAttribute("error", e.getMessage());

    return "itSupport/ourAims";
}
}

@RequestMapping("/ourAims/view")
public String viewOurAims(Model model) {
	
	List<OurAims> aims=ourAimsService.getAllOurAims();
	model.addAttribute("ourAimsList",aims);
	return "itSupport/viewOurAims";
}

@RequestMapping("/ourAims/update/{id}")	
public String updateOurAims(@PathVariable String id,Model model) {
	
	OurAims aims=ourAimsService.getOurAimsById(id);
	
	OurAimsForm form=new OurAimsForm();
	
	form.setTitle(aims.getTitle());
	form.setMediaUrl(aims.getOurAimsUrl());
	model.addAttribute("ourAimsForm",form);
	return"itSupport/updateOurAims";
}

@PostMapping("/ourAims/update/{id}")
public String processupdateOurAims(
    @PathVariable String id,
    @Validated(UpdateGroup.class)
    @ModelAttribute("ourAimsForm") OurAimsForm form,
    BindingResult bindingResult,
    HttpSession session,
    Model model) {

// VALIDATION
if (bindingResult.hasErrors()) {

    session.setAttribute("message",
            Message.builder()
                    .content("Please correct the following errors")
                    .type(MessageType.red)
                    .build());

    model.addAttribute("ourAimsForm", form);

    return "itSupport/ourAims";
}

OurAims aims = ourAimsService.getOurAimsById(id);
String oldId=aims.getId();

if (aims == null) {

    session.setAttribute("message",
            Message.builder()
                    .content("Our Aims record not found")
                    .type(MessageType.red)
                    .build());

    return "redirect:/tech/ourAims/view";
}

try {

    // CHECK NEW IMAGE
    if (form.getOurAimsMedia() != null && !form.getOurAimsMedia().isEmpty()) {
    	
    	// DELETE OLD IMAGE FIRST
    	cloudinaryService.deleteCloudinaryFile(id, "IMAGE");

        // UPLOAD NEW IMAGE FIRST
        String url = cloudinaryService.uploadFile(form.getOurAimsMedia(), oldId);

        // UPDATE IMAGE URL
        aims.setOurAimsUrl(url);

    }

    // UPDATE TITLE
    aims.setTitle(form.getTitle());

    // SAVE UPDATED RECORD
    ourAimsService.updateOurAims(aims);

    session.setAttribute("message",
            Message.builder()
                    .content("Our Aims updated successfully")
                    .type(MessageType.green)
                    .build());

    return "redirect:/tech/ourAims/view";

} catch (Exception e) {

    e.printStackTrace();

    model.addAttribute("ourAimsForm", form);
    model.addAttribute("error", e.getMessage());

    return "itSupport/ourAims";
}
}

@RequestMapping("/ourAims/delete/{id}")
public String deleteOurAims(@PathVariable String id, HttpSession session) {
	
	
	
	try {
		cloudinaryService.deleteCloudinaryFile(id, "IMAGE");
		ourAimsService.deleteOurAims(id);
	    Message message = Message.builder()
	            .content("Deleted Successfully")
	        .type(MessageType.green)
	        .build();
	
	session.setAttribute("message", message);
	return "redirect:/tech/ourAims/view";
	} catch (IOException e) {
		
		e.printStackTrace();
		return "itSupport/viewOurAims";
	}
	
}



}
