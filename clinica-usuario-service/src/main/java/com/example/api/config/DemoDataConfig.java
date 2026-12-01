package com.example.api.config;

import com.example.api.entity.Perfil;
import com.example.api.entity.Usuario;
import com.example.api.repository.PerfilRepository;
import com.example.api.repository.UsuarioRepository;
import com.example.api.service.SenhaService;
import java.time.Instant;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true")
public class DemoDataConfig {
    @Bean
    ApplicationRunner demoData(PerfilRepository perfis, UsuarioRepository usuarios, SenhaService senhas,
            @Value("${DEMO_ADMIN_EMAIL:admin@clinica.local}") String email,
            @Value("${DEMO_ADMIN_PASSWORD}") String senha) {
        return args -> {
            for (String nome : new String[]{"ADMINISTRADOR", "USUARIO", "COLABORADOR"}) {
                if (perfis.findByNomePerfil(nome).isEmpty()) {
                    Perfil perfil = new Perfil();
                    perfil.setNomePerfil(nome);
                    perfil.setDescricaoPerfil(nome);
                    perfis.save(perfil);
                }
            }
            if (usuarios.findByEmail(email).isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNome("Administrador de demonstração");
                admin.setEmail(email);
                admin.setSenha(senhas.gerarHash(senha));
                admin.setPerfilId(perfis.findByNomePerfil("ADMINISTRADOR").orElseThrow().getId());
                admin.setIdClinica(1);
                admin.setStatus(true);
                admin.setDataCadastro(Instant.now());
                usuarios.save(admin);
            }
        };
    }
}
