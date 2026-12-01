package com.example.api.config;
import com.example.api.service.SenhaService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.List;

@Configuration
@ConditionalOnProperty(name="app.demo.enabled",havingValue="true")
public class DemoDataConfig {
 @Bean ApplicationRunner demoData(JdbcTemplate jdbc,SenhaService senhas,PlatformTransactionManager manager,
  @Value("${DEMO_ADMIN_EMAIL:admin@clinica.local}")String email,@Value("${DEMO_ADMIN_PASSWORD}")String senha){
  return args->new TransactionTemplate(manager).executeWithoutResult(tx->{
   List<Long> existentes=jdbc.queryForList("select id_usuario from usuario where lower(email)=lower(?)",Long.class,email);
   if(!existentes.isEmpty())return;
   List<Long> clinicas=jdbc.queryForList("select id_clinica from clinica where cnpj='00000000000000'",Long.class);
   Long clinica=clinicas.isEmpty()?jdbc.queryForObject("insert into clinica(razao_social,nome_fantasia,cnpj,email) values('Clinica de Demonstracao','Clinica Demo','00000000000000',?) returning id_clinica",Long.class,email):clinicas.getFirst();
   Long setor=jdbc.queryForObject("insert into setor(id_clinica,nome,email,telefone) values(?,'Administracao',?,'00000000000') returning id_setor",Long.class,clinica,email);
   Long perfil=jdbc.queryForObject("select id_perfil from perfil where nome='ADMINISTRADOR'",Long.class);
   Long usuario=jdbc.queryForObject("insert into usuario(nome,email,senha_hash,id_clinica,id_perfil) values('Administrador de demonstracao',?,?,?,?) returning id_usuario",Long.class,email,senhas.gerarHash(senha),clinica,perfil);
   Long colaborador=jdbc.queryForObject("insert into colaborador(id_usuario,id_clinica,id_funcao,nome_completo,cpf,email,telefone,horario_trabalho,carga_horaria_semanal,id_setor) values(?,?,(select id_funcao from funcao where nome='ADMINISTRADOR'),'Administrador de demonstracao','00000000000',?,'00000000000','08:00 as 17:00',40,?) returning id_colaborador",Long.class,usuario,clinica,email,setor);
   jdbc.update("update setor set id_responsavel=? where id_setor=?",colaborador,setor);
  });
 }
}
