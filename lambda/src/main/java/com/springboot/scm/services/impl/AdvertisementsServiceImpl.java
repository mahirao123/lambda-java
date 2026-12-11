package com.springboot.scm.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.scm.entities.Advertisements;
import com.springboot.scm.repositories.AdvertisementsRepo;
import com.springboot.scm.services.AdvertisementsService;

@Service
public class AdvertisementsServiceImpl implements AdvertisementsService{

	@Autowired
	private AdvertisementsRepo advertisementsRepo;
	
	@Override
	public Advertisements saveAdvertisements(Advertisements adds) {
		adds.setAdvertisementId(UUID.randomUUID().toString());
	    
		return advertisementsRepo.save(adds);
		
	}

	@Override
	public List<Advertisements> getAllAdvertisements() {
		
		return advertisementsRepo.findAll();
	}

	@Override
	public Advertisements updateAdvertisements(Advertisements adds) {
	
		return advertisementsRepo.save(adds);
	}

	@Override
	public void deleteAdvertisements(String id) {
		
		advertisementsRepo.deleteById(id);
		
	}

	@Override
	public List<Advertisements> getActiveAdvertisements() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Optional<Advertisements> getByAdvertisementId(String id) {
	Advertisements slider=advertisementsRepo.findById(id).orElseThrow(()->new RuntimeException("Not Found"));
		return Optional.of(slider);
	}

}
