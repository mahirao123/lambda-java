package com.springboot.scm.forms;

import org.springframework.web.multipart.MultipartFile;

import com.springboot.scm.validator.CreateGroup;
import com.springboot.scm.validator.UpdateGroup;
import com.springboot.scm.validator.ValidImage;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OurAimsForm {
	
	@NotBlank(message="Title is required",groups = {CreateGroup.class, UpdateGroup.class})
	private String title;
	
	 private String mediaUrl;
	
	 @ValidImage(message = "File is  required",groups = {CreateGroup.class})
	private MultipartFile ourAimsMedia;

}
