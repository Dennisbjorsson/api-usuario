package com.api.usuarios.servico;

import com.api.usuarios.model.LoginRequest;
import com.api.usuarios.model.Usuario;
import com.api.usuarios.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;


@Service
public class UsuarioServico {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final UsuarioRepositorio usuarioRepositorio;

    public UsuarioServico(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    public Usuario cadastrarUsuario(Usuario usuario) {

        if (usuarioRepositorio.findByEmail(usuario.getEmail()).isPresent()) {
            throw new RuntimeException("Este email já está cadastrado!");
        }

        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

        return usuarioRepositorio.save(usuario);
    }


    public boolean autenticarUsuario(LoginRequest loginRequest) {

        Optional<Usuario> usuarioEncontrado =
                usuarioRepositorio.findByEmail(loginRequest.getEmail());

        if (usuarioEncontrado.isPresent()) {

            Usuario usuario = usuarioEncontrado.get();

            return passwordEncoder.matches(
                    loginRequest.getSenha(),
                    usuario.getSenha()
            );

        }

        return false;

    }
}
