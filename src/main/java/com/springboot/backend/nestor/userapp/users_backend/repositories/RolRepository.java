package com.springboot.backend.nestor.userapp.users_backend.repositories;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.springboot.backend.nestor.userapp.users_backend.entities.Role;



public interface RolRepository extends CrudRepository<Role, Long> {

    Optional<Role> findByName(String name);

}
