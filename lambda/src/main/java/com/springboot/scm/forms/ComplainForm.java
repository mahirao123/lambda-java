package com.springboot.scm.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ComplainForm {
	
	@NotBlank(message = "title is required")
	private String title;
	
	@NotBlank(message = " Form link is required")
	private String complainUrl;
	
	@Pattern(
		    regexp = "^(https?://)([\\w-]+\\.)+[\\w-]+(:\\d+)?(/[^\\s]*)?$",
		    message = "Please enter a valid HTTP/HTTPS URL"
		)
	private String complainResultUrl;

}
