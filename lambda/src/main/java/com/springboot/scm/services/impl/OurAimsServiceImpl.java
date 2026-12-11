package com.springboot.scm.services.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.scm.entities.OurAims;
import com.springboot.scm.repositories.OurAimsRepo;
import com.springboot.scm.services.OurAimsService;


@Service
public class OurAimsServiceImpl implements OurAimsService{

	@Autowired
	private OurAimsRepo ourAimsRepo;
	
	@Override
	public OurAims saveOurAims(OurAims aims) {
		
		return ourAimsRepo.save(aims);
	}

	@Override
	public OurAims updateOurAims(OurAims aims) {
		
		return ourAimsRepo.save(aims);
	}

	@Override
	public OurAims getOurAimsById(String id) {
		
		return ourAimsRepo.findById(id).orElse(null);
	}

	@Override
	public List<OurAims> getAllOurAims() {
		
		return ourAimsRepo.findAll();
	}

	@Override
	public void deleteOurAims(String id) {
		ourAimsRepo.deleteById(id);    
		
	}

}
