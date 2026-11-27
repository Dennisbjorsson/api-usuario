package com.api.usuarios.controlador;

import com.api.usuarios.model.LoginRequest;
import com.api.usuarios.model.Usuario;
import com.api.usuarios.servico.UsuarioServico;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioServico usuarioServico;

    public UsuarioController(UsuarioServico usuarioServico) {
        this.usuarioServico = usuarioServico;
    }
    @PostMapping
    public ResponseEntity<?> cadastrarUsuario(@RequestBody Usuario usuario) {

        try {
            Usuario novoUsuario = usuarioServico.cadastrarUsuario(usuario);

            return ResponseEntity.status(HttpStatus.CREATED).body(novoUsuario);

        } catch (RuntimeException erro) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(erro.getMessage());
        }
    }

     // Login de usuario

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody LoginRequest loginRequest,
            HttpSession session) {

        if (usuarioServico.autenticarUsuario(loginRequest)) {

            session.setAttribute("usuarioLogado", loginRequest.getEmail());

            session.setAttribute("inicioSessao", System.currentTimeMillis());

            return ResponseEntity.ok("Login realizado com sucesso!");

        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Email ou senha inválidos.");
    }

    @GetMapping("/acesso")
    public ResponseEntity<String> acessarAreaProtegida(HttpSession session) {

        String usuarioLogado = (String) session.getAttribute("usuarioLogado");

        Long inicioSessao = (Long) session.getAttribute("inicioSessao");

        if (usuarioLogado == null || inicioSessao == null) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Você não está logado!");

        }

        long tempoDecorrido = System.currentTimeMillis() - inicioSessao;

        if (tempoDecorrido >= 60000) {

            session.invalidate();

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Sua sessão expirou. Você não está logado!");

        }

        return ResponseEntity.ok("Acesso garantido!");

    }


}
