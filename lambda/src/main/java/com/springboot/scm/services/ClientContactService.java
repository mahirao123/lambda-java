package com.springboot.scm.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.springboot.scm.entities.ClientContact;

@Service
public interface ClientContactService {
	
	ClientContact saveClientContact(ClientContact clientContact);
	
	ClientContact updateClientContact(ClientContact clientContact);
	
	List<ClientContact>getAllClientContact();
	
	Optional<ClientContact>getByClientContactId(String id);
	
	void deleteClientContact(String id);

}
