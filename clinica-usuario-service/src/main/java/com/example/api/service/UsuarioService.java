package com.example.api.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.api.dto.UsuarioRequestDTO;
import com.example.api.dto.UsuarioResponseDTO;
import com.example.api.entity.Usuario;
import com.example.api.mapper.UsuarioMapper;
import com.example.api.repository.UsuarioRepository;

@Service 
public class UsuarioService {

    @Autowired 
    private UsuarioRepository usuarioRepository;

    @Autowired
    private SenhaService senhaService;

    @Autowired
    private PerfilService perfilService;

    public UsuarioResponseDTO getUsuarioById(long id) {
        Usuario usuario = usuarioRepository.findById((long) id).get();
        return UsuarioMapper.toResponse(usuario);
    }

    public UsuarioResponseDTO getUsuarioByEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado"));
        return UsuarioMapper.toResponse(usuario);
    }

    public List<UsuarioResponseDTO> getUsuarioByIdClinica(long idClinica) {
        List<Usuario> usuarios = usuarioRepository.findByIdClinica(idClinica);
        return usuarios.stream()
                .map(UsuarioMapper::toResponse)
                .collect(Collectors.toList());
    }

    public Usuario createUsuario(UsuarioRequestDTO usuario) {
        validarPerfil(usuario.getPerfilId());
        if (usuario.getSenha() == null || usuario.getSenha().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha deve ter pelo menos 8 caracteres");
        }
        Usuario usuarioEntity = UsuarioMapper.toRequest(usuario);

        usuarioEntity.setDataCadastro(java.time.Instant.now());
        usuarioEntity.setStatus(true);
        usuarioEntity.setSenha(senhaService.gerarHash(usuario.getSenha()));

        return usuarioRepository.save(usuarioEntity);
    }

    public Usuario updateUsuario(long id, UsuarioRequestDTO usuario) {
        validarPerfil(usuario.getPerfilId());
        Usuario usuarioEntity = usuarioRepository.findById((long) id).get();

        usuarioEntity.setNome(usuario.getNome());
        usuarioEntity.setEmail(usuario.getEmail());
        usuarioEntity.setIdClinica(usuario.getIdClinica());
        usuarioEntity.setPerfilId(usuario.getPerfilId());
        usuarioEntity.setStatus(usuario.getStatus());
        if (usuario.getSenha() != null && !usuario.getSenha().isBlank()) {
            if (usuario.getSenha().length() < 8) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha deve ter pelo menos 8 caracteres");
            usuarioEntity.setSenha(senhaService.gerarHash(usuario.getSenha()));
        }

        return usuarioRepository.save(usuarioEntity);
    }

    private void validarPerfil(Long perfilId) {
        try {
            perfilService.getPerfilById(perfilId);
        } catch (NoSuchElementException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um perfilId existente");
        }
    }

    public Usuario updateUsuarioStatus(long id, boolean status) {
        Usuario usuario = usuarioRepository.findById((long) id)
            .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado"));

        usuario.setStatus(status);
        return usuarioRepository.save(usuario);
    }

    public UsuarioResponseDTO deleteUsuario(long id) {
        Usuario usuario = usuarioRepository.findById((long) id)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado"));

        usuarioRepository.delete(usuario);

        return UsuarioMapper.toResponse(usuario);
    }

    public Usuario atualizarUltimoAcesso(long id) {
        Usuario usuario = usuarioRepository.findById((long) id)
            .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado"));

        usuario.setDataUltimoAcesso(java.time.Instant.now());
        return usuarioRepository.save(usuario);
    }

}
