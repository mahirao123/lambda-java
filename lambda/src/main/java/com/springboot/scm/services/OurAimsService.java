package com.springboot.scm.services;

import java.util.List;

import com.springboot.scm.entities.OurAims;

public interface OurAimsService {
	
	OurAims saveOurAims(OurAims aims);
	
	OurAims updateOurAims(OurAims aims);
	
	OurAims getOurAimsById(String id);
	
	List<OurAims>getAllOurAims();
	
	void deleteOurAims(String id);
	
	
	

}
