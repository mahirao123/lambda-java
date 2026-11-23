package com.springboot.scm.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.springboot.scm.entities.ClientContact;

@Repository
public interface ClientContactrepo extends JpaRepository<ClientContact,String>{

}
