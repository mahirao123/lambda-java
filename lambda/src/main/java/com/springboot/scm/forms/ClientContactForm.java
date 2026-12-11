package com.springboot.scm.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientContactForm {

	@NotBlank(message = "Title is required")
	private String title;
	
	@NotBlank(message = "Subject is required")
	private String subject;
	
	@Pattern(
		    regexp = "^(https?://)([\\w-]+\\.)+[\\w-]+(:\\d+)?(/[^\\s]*)?$",
		    message = "Please enter a valid HTTP/HTTPS URL"
		)
	
	private String url;
	
	
	@Pattern(
		    regexp = "^(https?://)([\\w-]+\\.)+[\\w-]+(:\\d+)?(/[^\\s]*)?$",
		    message = "Please enter a valid HTTP/HTTPS URL"
		)
	private String resultUrl;
	
}
