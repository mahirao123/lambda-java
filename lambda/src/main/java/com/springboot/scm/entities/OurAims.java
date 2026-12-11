package com.springboot.scm.entities;

import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OurAims {
	
	@Id
	private String Id;
	
	private String title;
	
	private String ourAimsUrl;

}
