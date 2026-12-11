package com.springboot.scm.services.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.scm.entities.ClientContact;
import com.springboot.scm.repositories.ClientContactRepo;
import com.springboot.scm.services.ClientContactService;

@Service
public class ClientContactServiceImpl implements ClientContactService{

	@Autowired
	private ClientContactRepo clientContactRepo;
	
	@Override
	public ClientContact saveClientContact(ClientContact clientContact) {
		
		return clientContactRepo.save(clientContact);
	}

	@Override
	public ClientContact updateClientContact(ClientContact clientContact) {
		
		return clientContactRepo.save(clientContact);
	}

	@Override
	public List<ClientContact> getAllClientContact() {
		
		return clientContactRepo.findAll();
	}

	@Override
	public Optional<ClientContact> getByClientContactId(String id) {
		
	return Optional.of(	clientContactRepo.findById(id).orElseThrow(()->new RuntimeException("Not Found")) );
		
	}

	@Override
	public void deleteClientContact(String id) {
		
		clientContactRepo.deleteById(id);
		
	}

	
}
