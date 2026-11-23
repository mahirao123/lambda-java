package com.springboot.scm.services;

import java.util.List;
import java.util.Optional;

import com.springboot.scm.entities.Advertisements;

public interface AdvertisementsService {

	Advertisements saveAdvertisements(Advertisements advertisement);
	
	List<Advertisements>getAllAdvertisements();
	
	Advertisements updateAdvertisements(Advertisements advertisement);
	
	void deleteAdvertisements(String id);
	
	List<Advertisements> getActiveAdvertisements();
	
	Optional<Advertisements> getByAdvertisementId(String id);
	
}
