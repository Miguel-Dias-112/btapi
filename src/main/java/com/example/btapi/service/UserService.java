package com.example.btapi.service;


import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.exception.SenhaInvalidaException;
import com.example.btapi.model.entity.Usr;
import com.example.btapi.model.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private UserRepository repository;

    public List<Usr> getUser() {
        return repository.findAll();
    }

    public Optional<Usr> getUserById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Usr save(Usr usr){
        validate(usr);
        return repository.save(usr);
    }

    public UserDetails auth(Usr usr){
        UserDetails user = loadUserByUsername(usr.getLogin());
        boolean senhasBatem = encoder.matches(usr.getPassword(), user.getPassword());

        if (senhasBatem){
            return user;
        }
        throw new SenhaInvalidaException();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Usr usr = repository.findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        String[] roles = usr.isAdmin()
                ? new String[]{"ADMIN", "USER"}
                : new String[]{"USER"};

        return User
                .builder()
                .username(usr.getLogin())
                .password(usr.getPassword())
                .roles(roles)
                .build();
    }

    @Transactional
    public void delete(Usr usr) {
        Objects.requireNonNull(usr.getId());
        repository.delete(usr);
    }

    public void validate(Usr usr) {
        if (usr.getLogin() == null || usr.getLogin().trim().equals("")) {
            throw new RegraNegocioException("Login inválido");
        }
        if (usr.getCpf() == null || usr.getCpf().trim().equals("")) {
            throw new RegraNegocioException("CPF inválido");
        }
    }
}