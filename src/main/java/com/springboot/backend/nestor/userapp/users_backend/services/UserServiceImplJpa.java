package com.springboot.backend.nestor.userapp.users_backend.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.backend.nestor.userapp.users_backend.entities.Role;
import com.springboot.backend.nestor.userapp.users_backend.entities.User;
import com.springboot.backend.nestor.userapp.users_backend.models.IUser;
import com.springboot.backend.nestor.userapp.users_backend.models.UserRequest;
import com.springboot.backend.nestor.userapp.users_backend.repositories.RolRepository;
import com.springboot.backend.nestor.userapp.users_backend.repositories.UserRepository;

@Service
public class UserServiceImplJpa implements UserService{

    private UserRepository repository;
    private PasswordEncoder passwordEncoder;
    private RolRepository rolRepository;

    public UserServiceImplJpa(UserRepository repository, PasswordEncoder passwordEncoder, RolRepository rolRepository) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.rolRepository = rolRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return (List<User>) this.repository.findAll();
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> findById(Long id) {
       return repository.findById(id);
    }

    @Transactional
    @Override
    public User save(User user) {
        user.setRoles(getRoles(user));
        user.setPassword(passwordEncoder.encode(user.getPassword()));
       return repository.save(user);
    }

    

    @Transactional
    @Override
    public void deleteById(Long id) {
         repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return this.repository.findAll(pageable);
    }

   
    @Override
    @Transactional
    public Optional<User> update(UserRequest user, Long id) {
        Optional<User> userOptional = repository.findById(id);

        if (userOptional.isPresent()) {
            User userBd = userOptional.get();
            userBd.setEmail(user.getEmail());
            userBd.setLastname(user.getLastname());
            userBd.setName(user.getName());           
            userBd.setUsername(user.getUsername());

           
            userBd.setRoles(getRoles(userBd));
            repository.save(userBd);
            return Optional.of(userBd);
        }
        return Optional.empty();
    }


    private List<Role> getRoles(IUser user) {
        List<Role>roles = new ArrayList<>();
        Optional<Role> optionalRoleUser = rolRepository.findByName("ROLE_USER");
        optionalRoleUser.ifPresent(role -> roles.add(role));
        if (user.isAdmin()){
            Optional<Role> optionalRoleAdmin = rolRepository.findByName("ROLE_ADMIN");
             optionalRoleAdmin.ifPresent(role -> roles.add(role));
        }
        return roles;
    }

}
