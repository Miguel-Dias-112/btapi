package com.example.btapi.api.controller;

import com.example.btapi.api.dto.CredenciaisDTO;
import com.example.btapi.api.dto.TokenDTO;
import com.example.btapi.api.dto.UserDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.exception.SenhaInvalidaException;
import com.example.btapi.model.entity.Usr;
import com.example.btapi.model.security.JwtService;
import com.example.btapi.service.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@CrossOrigin
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    private final UserService service;

    @GetMapping()
    public ResponseEntity get() {
        List<Usr> users = service.getUser();
        return ResponseEntity.ok(users.stream().map(UserDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Usr> user = service.getUserById(id);
        if (!user.isPresent()) {
            return new ResponseEntity("Usuário não encontrado", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(user.map(UserDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody UserDTO dto) {
        try {
            if (dto.getPassword() == null || dto.getPassword().trim().equals("") ||
                    dto.getPasswordRepeat() == null || dto.getPasswordRepeat().trim().equals("")) {
                return ResponseEntity.badRequest().body("Senha inválida");
            }
            if (!dto.getPassword().equals(dto.getPasswordRepeat())) {
                return ResponseEntity.badRequest().body("Senhas não conferem");
            }

            Usr user = convert(dto);
            String encryptedPassword = passwordEncoder.encode(dto.getPassword());
            user.setPassword(encryptedPassword);

            user = service.save(user);
            return new ResponseEntity(user, HttpStatus.CREATED);

        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/auth")
    public TokenDTO authenticate(@RequestBody CredenciaisDTO credentials) {
        try {
            Usr user = Usr.builder()
                    .login(credentials.getLogin())
                    .password(credentials.getPassword())
                    .build();

            UserDetails authenticatedUser = userService.auth(user);

            String token = jwtService.gerarToken(user);

            return new TokenDTO(user.getLogin(), token);

        } catch (UsernameNotFoundException | SenhaInvalidaException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody UserDTO dto) {
        if (!service.getUserById(id).isPresent()) {
            return new ResponseEntity("Usuário não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            if (dto.getPassword() == null || dto.getPassword().trim().equals("") ||
                    dto.getPasswordRepeat() == null || dto.getPasswordRepeat().trim().equals("")) {
                return ResponseEntity.badRequest().body("Senha inválida");
            }

            if (!dto.getPassword().equals(dto.getPasswordRepeat())) {
                return ResponseEntity.badRequest().body("Senhas não conferem");
            }

            Usr user = convert(dto);
            user.setId(id);

            service.save(user);

            return ResponseEntity.ok(user);

        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity delete(@PathVariable("id") Long id) {
        Optional<Usr> user = service.getUserById(id);

        if (!user.isPresent()) {
            return new ResponseEntity("Usuário não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            service.delete(user.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);

        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Usr convert(UserDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(dto, Usr.class);
    }
}