package com.example.btapi.api.controller;

import com.example.btapi.api.dto.CredenciaisDTO;
import com.example.btapi.api.dto.TokenDTO;
import com.example.btapi.api.dto.UserDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.exception.SenhaInvalidaException;
import com.example.btapi.model.entity.Usr;
import com.example.btapi.model.security.JwtService;
import com.example.btapi.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Users", description = "Endpoints para gerenciamento e autenticação de usuários")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    private final UserService service;

    @Operation(
            summary = "Listar usuários",
            description = "Retorna todos os usuários cadastrados no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuários retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<UserDTO>> get() {

        List<Usr> users = service.getUser();

        return ResponseEntity.ok(
                users.stream()
                        .map(UserDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar usuário por ID",
            description = "Retorna um usuário específico a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {

        Optional<Usr> user = service.getUserById(id);

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuário não encontrado");
        }

        return ResponseEntity.ok(UserDTO.create(user.get()));
    }

    @Operation(
            summary = "Cadastrar usuário",
            description = "Realiza o cadastro de um novo usuário."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody UserDTO dto) {

        try {

            if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()
                    || dto.getPasswordRepeat() == null || dto.getPasswordRepeat().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Senha inválida");
            }

            if (!dto.getPassword().equals(dto.getPasswordRepeat())) {
                return ResponseEntity.badRequest().body("Senhas não conferem");
            }

            Usr user = convert(dto);
            user.setPassword(passwordEncoder.encode(dto.getPassword()));

            user = service.save(user);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(UserDTO.create(user));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Autenticar usuário",
            description = "Autentica um usuário utilizando login e senha e retorna um token JWT."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticação realizada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Login ou senha inválidos")
    })
    @PostMapping("/auth")
    public TokenDTO authenticate(@RequestBody CredenciaisDTO credentials) {

        try {

            Usr user = Usr.builder()
                    .login(credentials.getLogin())
                    .password(credentials.getPassword())
                    .build();

            UserDetails authenticatedUser = userService.auth(user);

            String token = jwtService.gerarToken(user);

            return new TokenDTO(authenticatedUser.getUsername(), token);

        } catch (UsernameNotFoundException | SenhaInvalidaException e) {

            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar usuário",
            description = "Atualiza os dados de um usuário existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable("id") Long id,
                                    @RequestBody UserDTO dto) {

        if (service.getUserById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuário não encontrado");
        }

        try {

            if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()
                    || dto.getPasswordRepeat() == null || dto.getPasswordRepeat().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Senha inválida");
            }

            if (!dto.getPassword().equals(dto.getPasswordRepeat())) {
                return ResponseEntity.badRequest().body("Senhas não conferem");
            }

            Usr user = convert(dto);
            user.setId(id);
            user.setPassword(passwordEncoder.encode(dto.getPassword()));

            user = service.save(user);

            return ResponseEntity.ok(UserDTO.create(user));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir usuário",
            description = "Remove um usuário cadastrado do sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuário removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {

        Optional<Usr> user = service.getUserById(id);

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuário não encontrado");
        }

        try {

            service.delete(user.get());

            return ResponseEntity.noContent().build();

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private Usr convert(UserDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(dto, Usr.class);
    }
}