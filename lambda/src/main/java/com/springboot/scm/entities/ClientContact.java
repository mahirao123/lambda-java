package com.springboot.scm.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
public class ClientContact {
	
	@Id
	private String id;
	
	private String title;
	
	private String subject;
	
	private String url;
	
	private String resultUrl;

}
