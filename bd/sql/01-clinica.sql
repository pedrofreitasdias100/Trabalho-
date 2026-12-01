BEGIN;
SET LOCAL search_path = public, pg_catalog;
SET LOCAL TIME ZONE 'America/Sao_Paulo';
CREATE TABLE public.agendamento (
    id_agendamento bigint NOT NULL,
    id_colaborador bigint NOT NULL,
    id_paciente bigint NOT NULL,
    data_consulta date NOT NULL,
    hora_consulta time without time zone NOT NULL,
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status character varying(20) DEFAULT 'AGENDADO'::character varying NOT NULL,
    id_clinica bigint,
    id_setor bigint,
    id_especialidade bigint,
    id_convenio bigint,
    atendimento_particular boolean DEFAULT false NOT NULL,
    motivo_inativacao text,
    CONSTRAINT ck_agendamento_status CHECK (((status)::text = ANY ((ARRAY['AGENDADO'::character varying, 'FINALIZADO'::character varying, 'CANCELADO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE SEQUENCE public.agendamento_id_agendamento_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.agendamento_id_agendamento_seq OWNED BY public.agendamento.id_agendamento;

CREATE TABLE public.atendimento (
    id_atendimento bigint NOT NULL,
    id_prontuario bigint NOT NULL,
    id_paciente bigint NOT NULL,
    id_colaborador bigint NOT NULL,
    id_tipo_atendimento bigint NOT NULL,
    data_hora_inicio timestamp without time zone NOT NULL,
    sintomas text,
    diagnostico text,
    tratamento text,
    data_hora_encerramento timestamp without time zone,
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status character varying(20) DEFAULT 'EM_ANDAMENTO'::character varying NOT NULL,
    id_agendamento bigint,
    CONSTRAINT ck_atendimento_status CHECK (((status)::text = ANY ((ARRAY['EM_ANDAMENTO'::character varying, 'FINALIZADO'::character varying, 'CANCELADO'::character varying])::text[])))
);

CREATE SEQUENCE public.atendimento_id_atendimento_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.atendimento_id_atendimento_seq OWNED BY public.atendimento.id_atendimento;

CREATE TABLE public.atendimento_medicamento (
    id_atendimento_medicamento bigint NOT NULL,
    id_atendimento bigint NOT NULL,
    id_medicamento bigint NOT NULL,
    quantidade integer NOT NULL,
    dosagem character varying(100),
    horario_utilizacao time without time zone,
    observacao text,
    CONSTRAINT ck_atendimento_medicamento_quantidade CHECK ((quantidade > 0))
);

CREATE SEQUENCE public.atendimento_medicamento_id_atendimento_medicamento_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.atendimento_medicamento_id_atendimento_medicamento_seq OWNED BY public.atendimento_medicamento.id_atendimento_medicamento;

CREATE TABLE public.clinica (
    id_clinica bigint NOT NULL,
    razao_social character varying(200) NOT NULL,
    nome_fantasia character varying(200) NOT NULL,
    cnpj character varying(18) NOT NULL,
    email character varying(150) NOT NULL,
    atividade_principal character varying(200),
    missao text,
    alvara_localizacao character varying(100),
    alvara_funcionamento character varying(100),
    licenca_sanitaria character varying(100),
    registro_crm character varying(50),
    diretor_tecnico character varying(200),
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    data_inativacao timestamp without time zone,
    motivo_inativacao text,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    CONSTRAINT ck_clinica_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE SEQUENCE public.clinica_id_clinica_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.clinica_id_clinica_seq OWNED BY public.clinica.id_clinica;

CREATE TABLE public.colaborador (
    id_colaborador bigint NOT NULL,
    id_usuario bigint,
    id_clinica bigint NOT NULL,
    id_funcao bigint NOT NULL,
    id_especialidade bigint,
    id_conselho bigint,
    nome_completo character varying(200) NOT NULL,
    cpf character varying(14),
    email character varying(150),
    telefone character varying(20),
    registro_conselho character varying(50),
    horario_trabalho character varying(100),
    carga_horaria_semanal numeric(5,2),
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    data_inativacao timestamp without time zone,
    motivo_inativacao text,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    id_setor bigint,
    CONSTRAINT ck_colaborador_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE SEQUENCE public.colaborador_id_colaborador_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.colaborador_id_colaborador_seq OWNED BY public.colaborador.id_colaborador;

CREATE TABLE public.conselho_profissional (
    id_conselho bigint NOT NULL,
    nome character varying(100) NOT NULL,
    sigla character varying(20) NOT NULL
);

CREATE SEQUENCE public.conselho_profissional_id_conselho_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.conselho_profissional_id_conselho_seq OWNED BY public.conselho_profissional.id_conselho;

CREATE TABLE public.convenio (
    id_convenio bigint NOT NULL,
    id_clinica bigint NOT NULL,
    razao_social character varying(200) NOT NULL,
    nome_fantasia character varying(200),
    registro_ans character varying(50),
    cnpj character varying(18),
    inscricao_municipal character varying(50),
    codigo_prestador character varying(50),
    email character varying(150),
    telefone character varying(20),
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    data_inativacao timestamp without time zone,
    motivo_inativacao text,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    CONSTRAINT ck_convenio_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE SEQUENCE public.convenio_id_convenio_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.convenio_id_convenio_seq OWNED BY public.convenio.id_convenio;

CREATE TABLE public.endereco_clinica (
    id_endereco bigint NOT NULL,
    id_clinica bigint NOT NULL,
    rua character varying(200) NOT NULL,
    numero character varying(20),
    complemento character varying(100),
    bairro character varying(100) NOT NULL,
    cidade character varying(100) NOT NULL,
    estado character varying(100) NOT NULL,
    pais character varying(100) NOT NULL,
    cep character varying(10) NOT NULL
);

CREATE SEQUENCE public.endereco_clinica_id_endereco_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.endereco_clinica_id_endereco_seq OWNED BY public.endereco_clinica.id_endereco;

CREATE TABLE public.escala_atendimento (
    id_escala bigint NOT NULL,
    id_colaborador bigint NOT NULL,
    dia_semana character varying(15) NOT NULL,
    turno character varying(20) NOT NULL,
    hora_inicio time without time zone NOT NULL,
    hora_fim time without time zone NOT NULL,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    CONSTRAINT ck_escala_dia CHECK (((dia_semana)::text = ANY ((ARRAY['SEGUNDA'::character varying, 'TERCA'::character varying, 'QUARTA'::character varying, 'QUINTA'::character varying, 'SEXTA'::character varying, 'SABADO'::character varying, 'DOMINGO'::character varying])::text[]))),
    CONSTRAINT ck_escala_horario CHECK ((hora_fim > hora_inicio)),
    CONSTRAINT ck_escala_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[]))),
    CONSTRAINT ck_escala_turno CHECK (((turno)::text = ANY ((ARRAY['MANHA'::character varying, 'TARDE'::character varying, 'NOITE'::character varying])::text[])))
);

CREATE SEQUENCE public.escala_atendimento_id_escala_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.escala_atendimento_id_escala_seq OWNED BY public.escala_atendimento.id_escala;

CREATE TABLE public.especialidade (
    id_especialidade bigint NOT NULL,
    nome character varying(150) NOT NULL,
    descricao character varying(255)
);

CREATE SEQUENCE public.especialidade_id_especialidade_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.especialidade_id_especialidade_seq OWNED BY public.especialidade.id_especialidade;

CREATE TABLE public.estoque (
    id_estoque bigint NOT NULL,
    id_medicamento bigint NOT NULL,
    quantidade_atual integer DEFAULT 0 NOT NULL,
    quantidade_minima integer DEFAULT 10 NOT NULL,
    ultima_atualizacao timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT ck_estoque_minimo CHECK ((quantidade_minima >= 0)),
    CONSTRAINT ck_estoque_quantidade CHECK ((quantidade_atual >= 0))
);

CREATE SEQUENCE public.estoque_id_estoque_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.estoque_id_estoque_seq OWNED BY public.estoque.id_estoque;

CREATE TABLE public.funcao (
    id_funcao bigint NOT NULL,
    nome character varying(100) NOT NULL,
    descricao character varying(255)
);

CREATE SEQUENCE public.funcao_id_funcao_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.funcao_id_funcao_seq OWNED BY public.funcao.id_funcao;

CREATE TABLE public.log_auditoria (
    id_log bigint NOT NULL,
    id_usuario bigint,
    acao character varying(50) NOT NULL,
    entidade character varying(100),
    id_registro bigint,
    data_hora timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    endereco_ip character varying(45),
    descricao text,
    resultado character varying(20) DEFAULT 'SUCESSO'::character varying NOT NULL,
    CONSTRAINT ck_log_resultado CHECK (((resultado)::text = ANY ((ARRAY['SUCESSO'::character varying, 'ERRO'::character varying])::text[])))
);

CREATE SEQUENCE public.log_auditoria_id_log_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.log_auditoria_id_log_seq OWNED BY public.log_auditoria.id_log;

CREATE TABLE public.medicamento (
    id_medicamento bigint NOT NULL,
    nome character varying(200) NOT NULL,
    descricao text,
    fornecedor character varying(200),
    forma_armazenamento character varying(100),
    quantidade_minima integer DEFAULT 10 NOT NULL,
    data_validade date,
    data_aquisicao date,
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    motivo_inativacao text,
    CONSTRAINT ck_medicamento_quantidade_minima CHECK ((quantidade_minima >= 0)),
    CONSTRAINT ck_medicamento_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE SEQUENCE public.medicamento_id_medicamento_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.medicamento_id_medicamento_seq OWNED BY public.medicamento.id_medicamento;

CREATE TABLE public.movimentacao_estoque (
    id_movimentacao bigint NOT NULL,
    id_medicamento bigint NOT NULL,
    id_colaborador bigint,
    tipo_movimentacao character varying(30) NOT NULL,
    quantidade integer NOT NULL,
    data_hora timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    observacao text,
    id_usuario_entrega bigint,
    saldo_resultante integer,
    CONSTRAINT ck_movimentacao_quantidade CHECK ((quantidade > 0)),
    CONSTRAINT ck_movimentacao_tipo CHECK (((tipo_movimentacao)::text = ANY ((ARRAY['ENTRADA'::character varying, 'SAIDA'::character varying, 'DEVOLUCAO'::character varying, 'AJUSTE'::character varying])::text[])))
);

CREATE SEQUENCE public.movimentacao_estoque_id_movimentacao_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.movimentacao_estoque_id_movimentacao_seq OWNED BY public.movimentacao_estoque.id_movimentacao;

CREATE TABLE public.orientacao_enfermagem (
    id_orientacao bigint NOT NULL,
    id_atendimento bigint NOT NULL,
    id_colaborador bigint NOT NULL,
    orientacao text NOT NULL,
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    CONSTRAINT ck_orientacao_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE SEQUENCE public.orientacao_enfermagem_id_orientacao_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.orientacao_enfermagem_id_orientacao_seq OWNED BY public.orientacao_enfermagem.id_orientacao;

CREATE TABLE public.paciente (
    id_paciente bigint NOT NULL,
    nome_completo character varying(200) NOT NULL,
    cpf character varying(14),
    data_nascimento date,
    sexo character varying(30),
    telefone character varying(20),
    email character varying(150),
    endereco character varying(255),
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    data_inativacao timestamp without time zone,
    motivo_inativacao text,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    CONSTRAINT ck_paciente_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE TABLE public.paciente_convenio (
    id_paciente_convenio bigint NOT NULL,
    id_paciente bigint NOT NULL,
    id_convenio bigint NOT NULL,
    numero_carteira character varying(100),
    validade date,
    ativo boolean DEFAULT true NOT NULL
);

CREATE SEQUENCE public.paciente_convenio_id_paciente_convenio_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.paciente_convenio_id_paciente_convenio_seq OWNED BY public.paciente_convenio.id_paciente_convenio;

CREATE SEQUENCE public.paciente_id_paciente_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.paciente_id_paciente_seq OWNED BY public.paciente.id_paciente;

CREATE TABLE public.perfil (
    id_perfil bigint NOT NULL,
    nome character varying(50) NOT NULL,
    descricao character varying(255)
);

CREATE SEQUENCE public.perfil_id_perfil_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.perfil_id_perfil_seq OWNED BY public.perfil.id_perfil;

CREATE TABLE public.prontuario (
    id_prontuario bigint NOT NULL,
    id_paciente bigint NOT NULL,
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    data_inativacao timestamp without time zone,
    motivo_inativacao text,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    id_convenio bigint,
    CONSTRAINT ck_prontuario_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE SEQUENCE public.prontuario_id_prontuario_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.prontuario_id_prontuario_seq OWNED BY public.prontuario.id_prontuario;

CREATE TABLE public.proprietario_clinica (
    id_proprietario bigint NOT NULL,
    id_clinica bigint NOT NULL,
    nome_completo character varying(200) NOT NULL,
    cpf character varying(14),
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    motivo_inativacao text,
    CONSTRAINT ck_proprietario_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE SEQUENCE public.proprietario_clinica_id_proprietario_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.proprietario_clinica_id_proprietario_seq OWNED BY public.proprietario_clinica.id_proprietario;

CREATE TABLE public.setor (
    id_setor bigint NOT NULL,
    id_clinica bigint NOT NULL,
    id_responsavel bigint,
    nome character varying(150) NOT NULL,
    email character varying(150),
    telefone character varying(20),
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    data_inativacao timestamp without time zone,
    motivo_inativacao text,
    status character varying(20) DEFAULT 'ATIVO'::character varying NOT NULL,
    CONSTRAINT ck_setor_status CHECK (((status)::text = ANY ((ARRAY['ATIVO'::character varying, 'INATIVO'::character varying])::text[])))
);

CREATE SEQUENCE public.setor_id_setor_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.setor_id_setor_seq OWNED BY public.setor.id_setor;

CREATE TABLE public.solicitacao_medicamento (
    id_solicitacao bigint NOT NULL,
    id_medicamento bigint NOT NULL,
    id_colaborador_solicitante bigint NOT NULL,
    id_usuario_aprovador bigint,
    quantidade integer NOT NULL,
    justificativa text NOT NULL,
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    data_aprovacao timestamp without time zone,
    status character varying(30) DEFAULT 'SOLICITADA'::character varying NOT NULL,
    motivo_reprovacao text,
    id_usuario_entregador bigint,
    CONSTRAINT ck_solicitacao_quantidade CHECK ((quantidade > 0)),
    CONSTRAINT ck_solicitacao_status CHECK (((status)::text = ANY ((ARRAY['SOLICITADA'::character varying, 'APROVADA'::character varying, 'REPROVADA'::character varying, 'ATENDIDA'::character varying, 'CANCELADA'::character varying])::text[])))
);

CREATE SEQUENCE public.solicitacao_medicamento_id_solicitacao_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.solicitacao_medicamento_id_solicitacao_seq OWNED BY public.solicitacao_medicamento.id_solicitacao;

CREATE TABLE public.telefone_clinica (
    id_telefone bigint NOT NULL,
    id_clinica bigint NOT NULL,
    numero character varying(20) NOT NULL,
    tipo character varying(30),
    ativo boolean DEFAULT true NOT NULL
);

CREATE SEQUENCE public.telefone_clinica_id_telefone_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.telefone_clinica_id_telefone_seq OWNED BY public.telefone_clinica.id_telefone;

CREATE TABLE public.tipo_atendimento (
    id_tipo_atendimento bigint NOT NULL,
    nome character varying(50) NOT NULL
);

CREATE SEQUENCE public.tipo_atendimento_id_tipo_atendimento_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.tipo_atendimento_id_tipo_atendimento_seq OWNED BY public.tipo_atendimento.id_tipo_atendimento;

CREATE TABLE public.usuario (
    id_usuario bigint NOT NULL,
    nome character varying(200) NOT NULL,
    email character varying(150) NOT NULL,
    senha character varying(255) NOT NULL,
    data_cadastro timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    ultimo_acesso timestamp without time zone,
    id_clinica bigint,
    status boolean DEFAULT true NOT NULL,
    motivo_inativacao text
);

CREATE SEQUENCE public.usuario_id_usuario_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.usuario_id_usuario_seq OWNED BY public.usuario.id_usuario;

CREATE TABLE public.usuario_perfil (
    id_usuario bigint NOT NULL,
    id_perfil bigint NOT NULL
);

ALTER TABLE ONLY public.agendamento ALTER COLUMN id_agendamento SET DEFAULT nextval('public.agendamento_id_agendamento_seq'::regclass);

ALTER TABLE ONLY public.atendimento ALTER COLUMN id_atendimento SET DEFAULT nextval('public.atendimento_id_atendimento_seq'::regclass);

ALTER TABLE ONLY public.atendimento_medicamento ALTER COLUMN id_atendimento_medicamento SET DEFAULT nextval('public.atendimento_medicamento_id_atendimento_medicamento_seq'::regclass);

ALTER TABLE ONLY public.clinica ALTER COLUMN id_clinica SET DEFAULT nextval('public.clinica_id_clinica_seq'::regclass);

ALTER TABLE ONLY public.colaborador ALTER COLUMN id_colaborador SET DEFAULT nextval('public.colaborador_id_colaborador_seq'::regclass);

ALTER TABLE ONLY public.conselho_profissional ALTER COLUMN id_conselho SET DEFAULT nextval('public.conselho_profissional_id_conselho_seq'::regclass);

ALTER TABLE ONLY public.convenio ALTER COLUMN id_convenio SET DEFAULT nextval('public.convenio_id_convenio_seq'::regclass);

ALTER TABLE ONLY public.endereco_clinica ALTER COLUMN id_endereco SET DEFAULT nextval('public.endereco_clinica_id_endereco_seq'::regclass);

ALTER TABLE ONLY public.escala_atendimento ALTER COLUMN id_escala SET DEFAULT nextval('public.escala_atendimento_id_escala_seq'::regclass);

ALTER TABLE ONLY public.especialidade ALTER COLUMN id_especialidade SET DEFAULT nextval('public.especialidade_id_especialidade_seq'::regclass);

ALTER TABLE ONLY public.estoque ALTER COLUMN id_estoque SET DEFAULT nextval('public.estoque_id_estoque_seq'::regclass);

ALTER TABLE ONLY public.funcao ALTER COLUMN id_funcao SET DEFAULT nextval('public.funcao_id_funcao_seq'::regclass);

ALTER TABLE ONLY public.log_auditoria ALTER COLUMN id_log SET DEFAULT nextval('public.log_auditoria_id_log_seq'::regclass);

ALTER TABLE ONLY public.medicamento ALTER COLUMN id_medicamento SET DEFAULT nextval('public.medicamento_id_medicamento_seq'::regclass);

ALTER TABLE ONLY public.movimentacao_estoque ALTER COLUMN id_movimentacao SET DEFAULT nextval('public.movimentacao_estoque_id_movimentacao_seq'::regclass);

ALTER TABLE ONLY public.orientacao_enfermagem ALTER COLUMN id_orientacao SET DEFAULT nextval('public.orientacao_enfermagem_id_orientacao_seq'::regclass);

ALTER TABLE ONLY public.paciente ALTER COLUMN id_paciente SET DEFAULT nextval('public.paciente_id_paciente_seq'::regclass);

ALTER TABLE ONLY public.paciente_convenio ALTER COLUMN id_paciente_convenio SET DEFAULT nextval('public.paciente_convenio_id_paciente_convenio_seq'::regclass);

ALTER TABLE ONLY public.perfil ALTER COLUMN id_perfil SET DEFAULT nextval('public.perfil_id_perfil_seq'::regclass);

ALTER TABLE ONLY public.prontuario ALTER COLUMN id_prontuario SET DEFAULT nextval('public.prontuario_id_prontuario_seq'::regclass);

ALTER TABLE ONLY public.proprietario_clinica ALTER COLUMN id_proprietario SET DEFAULT nextval('public.proprietario_clinica_id_proprietario_seq'::regclass);

ALTER TABLE ONLY public.setor ALTER COLUMN id_setor SET DEFAULT nextval('public.setor_id_setor_seq'::regclass);

ALTER TABLE ONLY public.solicitacao_medicamento ALTER COLUMN id_solicitacao SET DEFAULT nextval('public.solicitacao_medicamento_id_solicitacao_seq'::regclass);

ALTER TABLE ONLY public.telefone_clinica ALTER COLUMN id_telefone SET DEFAULT nextval('public.telefone_clinica_id_telefone_seq'::regclass);

ALTER TABLE ONLY public.tipo_atendimento ALTER COLUMN id_tipo_atendimento SET DEFAULT nextval('public.tipo_atendimento_id_tipo_atendimento_seq'::regclass);

ALTER TABLE ONLY public.usuario ALTER COLUMN id_usuario SET DEFAULT nextval('public.usuario_id_usuario_seq'::regclass);

ALTER TABLE ONLY public.agendamento
    ADD CONSTRAINT agendamento_pkey PRIMARY KEY (id_agendamento);

ALTER TABLE ONLY public.atendimento_medicamento
    ADD CONSTRAINT atendimento_medicamento_pkey PRIMARY KEY (id_atendimento_medicamento);

ALTER TABLE ONLY public.atendimento
    ADD CONSTRAINT atendimento_pkey PRIMARY KEY (id_atendimento);

ALTER TABLE ONLY public.clinica
    ADD CONSTRAINT clinica_cnpj_key UNIQUE (cnpj);

ALTER TABLE ONLY public.clinica
    ADD CONSTRAINT clinica_pkey PRIMARY KEY (id_clinica);

ALTER TABLE ONLY public.colaborador
    ADD CONSTRAINT colaborador_cpf_key UNIQUE (cpf);

ALTER TABLE ONLY public.colaborador
    ADD CONSTRAINT colaborador_pkey PRIMARY KEY (id_colaborador);

ALTER TABLE ONLY public.conselho_profissional
    ADD CONSTRAINT conselho_profissional_pkey PRIMARY KEY (id_conselho);

ALTER TABLE ONLY public.conselho_profissional
    ADD CONSTRAINT conselho_profissional_sigla_key UNIQUE (sigla);

ALTER TABLE ONLY public.convenio
    ADD CONSTRAINT convenio_pkey PRIMARY KEY (id_convenio);

ALTER TABLE ONLY public.endereco_clinica
    ADD CONSTRAINT endereco_clinica_pkey PRIMARY KEY (id_endereco);

ALTER TABLE ONLY public.escala_atendimento
    ADD CONSTRAINT escala_atendimento_pkey PRIMARY KEY (id_escala);

ALTER TABLE ONLY public.especialidade
    ADD CONSTRAINT especialidade_nome_key UNIQUE (nome);

ALTER TABLE ONLY public.especialidade
    ADD CONSTRAINT especialidade_pkey PRIMARY KEY (id_especialidade);

ALTER TABLE ONLY public.estoque
    ADD CONSTRAINT estoque_id_medicamento_key UNIQUE (id_medicamento);

ALTER TABLE ONLY public.estoque
    ADD CONSTRAINT estoque_pkey PRIMARY KEY (id_estoque);

ALTER TABLE ONLY public.funcao
    ADD CONSTRAINT funcao_nome_key UNIQUE (nome);

ALTER TABLE ONLY public.funcao
    ADD CONSTRAINT funcao_pkey PRIMARY KEY (id_funcao);

ALTER TABLE ONLY public.log_auditoria
    ADD CONSTRAINT log_auditoria_pkey PRIMARY KEY (id_log);

ALTER TABLE ONLY public.medicamento
    ADD CONSTRAINT medicamento_pkey PRIMARY KEY (id_medicamento);

ALTER TABLE ONLY public.movimentacao_estoque
    ADD CONSTRAINT movimentacao_estoque_pkey PRIMARY KEY (id_movimentacao);

ALTER TABLE ONLY public.orientacao_enfermagem
    ADD CONSTRAINT orientacao_enfermagem_pkey PRIMARY KEY (id_orientacao);

ALTER TABLE ONLY public.paciente_convenio
    ADD CONSTRAINT paciente_convenio_pkey PRIMARY KEY (id_paciente_convenio);

ALTER TABLE ONLY public.paciente
    ADD CONSTRAINT paciente_cpf_key UNIQUE (cpf);

ALTER TABLE ONLY public.paciente
    ADD CONSTRAINT paciente_pkey PRIMARY KEY (id_paciente);

ALTER TABLE ONLY public.perfil
    ADD CONSTRAINT perfil_nome_key UNIQUE (nome);

ALTER TABLE ONLY public.perfil
    ADD CONSTRAINT perfil_pkey PRIMARY KEY (id_perfil);

ALTER TABLE ONLY public.prontuario
    ADD CONSTRAINT prontuario_id_paciente_key UNIQUE (id_paciente);

ALTER TABLE ONLY public.prontuario
    ADD CONSTRAINT prontuario_pkey PRIMARY KEY (id_prontuario);

ALTER TABLE ONLY public.proprietario_clinica
    ADD CONSTRAINT proprietario_clinica_pkey PRIMARY KEY (id_proprietario);

ALTER TABLE ONLY public.setor
    ADD CONSTRAINT setor_pkey PRIMARY KEY (id_setor);

ALTER TABLE ONLY public.solicitacao_medicamento
    ADD CONSTRAINT solicitacao_medicamento_pkey PRIMARY KEY (id_solicitacao);

ALTER TABLE ONLY public.telefone_clinica
    ADD CONSTRAINT telefone_clinica_pkey PRIMARY KEY (id_telefone);

ALTER TABLE ONLY public.tipo_atendimento
    ADD CONSTRAINT tipo_atendimento_nome_key UNIQUE (nome);

ALTER TABLE ONLY public.tipo_atendimento
    ADD CONSTRAINT tipo_atendimento_pkey PRIMARY KEY (id_tipo_atendimento);

ALTER TABLE ONLY public.usuario
    ADD CONSTRAINT usuario_email_key UNIQUE (email);

ALTER TABLE ONLY public.usuario_perfil
    ADD CONSTRAINT usuario_perfil_pkey PRIMARY KEY (id_usuario, id_perfil);

ALTER TABLE ONLY public.usuario
    ADD CONSTRAINT usuario_pkey PRIMARY KEY (id_usuario);

ALTER TABLE ONLY public.agendamento
    ADD CONSTRAINT fk_agendamento_clinica FOREIGN KEY (id_clinica) REFERENCES public.clinica(id_clinica);

ALTER TABLE ONLY public.agendamento
    ADD CONSTRAINT fk_agendamento_colaborador FOREIGN KEY (id_colaborador) REFERENCES public.colaborador(id_colaborador);

ALTER TABLE ONLY public.agendamento
    ADD CONSTRAINT fk_agendamento_convenio FOREIGN KEY (id_convenio) REFERENCES public.convenio(id_convenio);

ALTER TABLE ONLY public.agendamento
    ADD CONSTRAINT fk_agendamento_especialidade FOREIGN KEY (id_especialidade) REFERENCES public.especialidade(id_especialidade);

ALTER TABLE ONLY public.agendamento
    ADD CONSTRAINT fk_agendamento_paciente FOREIGN KEY (id_paciente) REFERENCES public.paciente(id_paciente);

ALTER TABLE ONLY public.agendamento
    ADD CONSTRAINT fk_agendamento_setor FOREIGN KEY (id_setor) REFERENCES public.setor(id_setor);

ALTER TABLE ONLY public.atendimento
    ADD CONSTRAINT fk_atendimento_agendamento FOREIGN KEY (id_agendamento) REFERENCES public.agendamento(id_agendamento);

ALTER TABLE ONLY public.atendimento
    ADD CONSTRAINT fk_atendimento_colaborador FOREIGN KEY (id_colaborador) REFERENCES public.colaborador(id_colaborador);

ALTER TABLE ONLY public.atendimento_medicamento
    ADD CONSTRAINT fk_atendimento_medicamento_atendimento FOREIGN KEY (id_atendimento) REFERENCES public.atendimento(id_atendimento);

ALTER TABLE ONLY public.atendimento_medicamento
    ADD CONSTRAINT fk_atendimento_medicamento_medicamento FOREIGN KEY (id_medicamento) REFERENCES public.medicamento(id_medicamento);

ALTER TABLE ONLY public.atendimento
    ADD CONSTRAINT fk_atendimento_paciente FOREIGN KEY (id_paciente) REFERENCES public.paciente(id_paciente);

ALTER TABLE ONLY public.atendimento
    ADD CONSTRAINT fk_atendimento_prontuario FOREIGN KEY (id_prontuario) REFERENCES public.prontuario(id_prontuario);

ALTER TABLE ONLY public.atendimento
    ADD CONSTRAINT fk_atendimento_tipo FOREIGN KEY (id_tipo_atendimento) REFERENCES public.tipo_atendimento(id_tipo_atendimento);

ALTER TABLE ONLY public.colaborador
    ADD CONSTRAINT fk_colaborador_clinica FOREIGN KEY (id_clinica) REFERENCES public.clinica(id_clinica);

ALTER TABLE ONLY public.colaborador
    ADD CONSTRAINT fk_colaborador_conselho FOREIGN KEY (id_conselho) REFERENCES public.conselho_profissional(id_conselho);

ALTER TABLE ONLY public.colaborador
    ADD CONSTRAINT fk_colaborador_especialidade FOREIGN KEY (id_especialidade) REFERENCES public.especialidade(id_especialidade);

ALTER TABLE ONLY public.colaborador
    ADD CONSTRAINT fk_colaborador_funcao FOREIGN KEY (id_funcao) REFERENCES public.funcao(id_funcao);

ALTER TABLE ONLY public.colaborador
    ADD CONSTRAINT fk_colaborador_setor FOREIGN KEY (id_setor) REFERENCES public.setor(id_setor);

ALTER TABLE ONLY public.colaborador
    ADD CONSTRAINT fk_colaborador_usuario FOREIGN KEY (id_usuario) REFERENCES public.usuario(id_usuario);

ALTER TABLE ONLY public.convenio
    ADD CONSTRAINT fk_convenio_clinica FOREIGN KEY (id_clinica) REFERENCES public.clinica(id_clinica);

ALTER TABLE ONLY public.endereco_clinica
    ADD CONSTRAINT fk_endereco_clinica FOREIGN KEY (id_clinica) REFERENCES public.clinica(id_clinica);

ALTER TABLE ONLY public.escala_atendimento
    ADD CONSTRAINT fk_escala_colaborador FOREIGN KEY (id_colaborador) REFERENCES public.colaborador(id_colaborador);

ALTER TABLE ONLY public.estoque
    ADD CONSTRAINT fk_estoque_medicamento FOREIGN KEY (id_medicamento) REFERENCES public.medicamento(id_medicamento);

ALTER TABLE ONLY public.log_auditoria
    ADD CONSTRAINT fk_log_usuario FOREIGN KEY (id_usuario) REFERENCES public.usuario(id_usuario);

ALTER TABLE ONLY public.movimentacao_estoque
    ADD CONSTRAINT fk_movimentacao_colaborador FOREIGN KEY (id_colaborador) REFERENCES public.colaborador(id_colaborador);

ALTER TABLE ONLY public.movimentacao_estoque
    ADD CONSTRAINT fk_movimentacao_medicamento FOREIGN KEY (id_medicamento) REFERENCES public.medicamento(id_medicamento);

ALTER TABLE ONLY public.movimentacao_estoque
    ADD CONSTRAINT fk_movimentacao_usuario_entrega FOREIGN KEY (id_usuario_entrega) REFERENCES public.usuario(id_usuario);

ALTER TABLE ONLY public.orientacao_enfermagem
    ADD CONSTRAINT fk_orientacao_atendimento FOREIGN KEY (id_atendimento) REFERENCES public.atendimento(id_atendimento);

ALTER TABLE ONLY public.orientacao_enfermagem
    ADD CONSTRAINT fk_orientacao_colaborador FOREIGN KEY (id_colaborador) REFERENCES public.colaborador(id_colaborador);

ALTER TABLE ONLY public.paciente_convenio
    ADD CONSTRAINT fk_paciente_convenio_convenio FOREIGN KEY (id_convenio) REFERENCES public.convenio(id_convenio);

ALTER TABLE ONLY public.paciente_convenio
    ADD CONSTRAINT fk_paciente_convenio_paciente FOREIGN KEY (id_paciente) REFERENCES public.paciente(id_paciente);

ALTER TABLE ONLY public.prontuario
    ADD CONSTRAINT fk_prontuario_convenio FOREIGN KEY (id_convenio) REFERENCES public.convenio(id_convenio);

ALTER TABLE ONLY public.prontuario
    ADD CONSTRAINT fk_prontuario_paciente FOREIGN KEY (id_paciente) REFERENCES public.paciente(id_paciente);

ALTER TABLE ONLY public.proprietario_clinica
    ADD CONSTRAINT fk_proprietario_clinica FOREIGN KEY (id_clinica) REFERENCES public.clinica(id_clinica);

ALTER TABLE ONLY public.setor
    ADD CONSTRAINT fk_setor_clinica FOREIGN KEY (id_clinica) REFERENCES public.clinica(id_clinica);

ALTER TABLE ONLY public.setor
    ADD CONSTRAINT fk_setor_responsavel FOREIGN KEY (id_responsavel) REFERENCES public.colaborador(id_colaborador);

ALTER TABLE ONLY public.solicitacao_medicamento
    ADD CONSTRAINT fk_solicitacao_colaborador FOREIGN KEY (id_colaborador_solicitante) REFERENCES public.colaborador(id_colaborador);

ALTER TABLE ONLY public.solicitacao_medicamento
    ADD CONSTRAINT fk_solicitacao_medicamento FOREIGN KEY (id_medicamento) REFERENCES public.medicamento(id_medicamento);

ALTER TABLE ONLY public.solicitacao_medicamento
    ADD CONSTRAINT fk_solicitacao_usuario FOREIGN KEY (id_usuario_aprovador) REFERENCES public.usuario(id_usuario);

ALTER TABLE ONLY public.solicitacao_medicamento
    ADD CONSTRAINT fk_solicitacao_usuario_entregador FOREIGN KEY (id_usuario_entregador) REFERENCES public.usuario(id_usuario);

ALTER TABLE ONLY public.telefone_clinica
    ADD CONSTRAINT fk_telefone_clinica FOREIGN KEY (id_clinica) REFERENCES public.clinica(id_clinica);

ALTER TABLE ONLY public.usuario
    ADD CONSTRAINT fk_usuario_clinica FOREIGN KEY (id_clinica) REFERENCES public.clinica(id_clinica);

ALTER TABLE ONLY public.usuario_perfil
    ADD CONSTRAINT fk_usuario_perfil_perfil FOREIGN KEY (id_perfil) REFERENCES public.perfil(id_perfil);

ALTER TABLE ONLY public.usuario_perfil
    ADD CONSTRAINT fk_usuario_perfil_usuario FOREIGN KEY (id_usuario) REFERENCES public.usuario(id_usuario);

-- ADEQUACOES AO FRONT
-- Identidade / acesso: status e a unica fonte de atividade.
ALTER TABLE usuario RENAME COLUMN senha TO senha_hash;
ALTER TABLE usuario ADD COLUMN data_inativacao timestamp;
ALTER TABLE usuario ALTER COLUMN id_clinica SET NOT NULL;
CREATE UNIQUE INDEX uq_usuario_email_normalizado ON usuario (lower(email));
ALTER TABLE colaborador ADD CONSTRAINT uq_colaborador_usuario UNIQUE (id_usuario);

-- O front envia strings para funcao/especialidade/conselho, e IDs nos vinculos.
-- funcao.nome e tipo_atendimento.nome armazenam os CODIGOS do front.
ALTER TABLE colaborador ALTER COLUMN cpf SET NOT NULL;
ALTER TABLE colaborador ALTER COLUMN email SET NOT NULL;
ALTER TABLE colaborador ALTER COLUMN telefone SET NOT NULL;
ALTER TABLE colaborador ALTER COLUMN id_setor SET NOT NULL;
ALTER TABLE colaborador ALTER COLUMN horario_trabalho SET NOT NULL;
ALTER TABLE colaborador ALTER COLUMN carga_horaria_semanal SET NOT NULL;
ALTER TABLE colaborador ADD CONSTRAINT ck_carga CHECK (carga_horaria_semanal > 0 AND carga_horaria_semanal <= 168);
ALTER TABLE colaborador ADD CONSTRAINT uq_colaborador_clinica UNIQUE (id_colaborador, id_clinica);
ALTER TABLE setor ADD CONSTRAINT uq_setor_clinica UNIQUE (id_setor, id_clinica);
ALTER TABLE colaborador ADD CONSTRAINT fk_colaborador_setor_clinica FOREIGN KEY (id_setor, id_clinica) REFERENCES setor(id_setor,id_clinica);
ALTER TABLE setor ADD CONSTRAINT fk_responsavel_clinica FOREIGN KEY (id_responsavel,id_clinica) REFERENCES colaborador(id_colaborador,id_clinica) DEFERRABLE INITIALLY DEFERRED;
-- responsavel nulo permitido SOMENTE para bootstrap; API exige no CRUD normal.
ALTER TABLE escala_atendimento DROP CONSTRAINT ck_escala_dia;
ALTER TABLE escala_atendimento ADD CONSTRAINT ck_escala_dia CHECK (dia_semana IN ('SEG','TER','QUA','QUI','SEX','SAB'));
CREATE UNIQUE INDEX uq_escala_ativa ON escala_atendimento(id_colaborador,dia_semana,turno) WHERE status='ATIVO';

-- Clinica: um endereco, dois telefones tipados e lista de proprietarios.
ALTER TABLE endereco_clinica ADD CONSTRAINT uq_endereco_clinica UNIQUE(id_clinica);
ALTER TABLE telefone_clinica ADD CONSTRAINT ck_telefone_tipo CHECK(tipo IN ('FIXO','CELULAR'));
ALTER TABLE telefone_clinica ALTER COLUMN tipo SET NOT NULL;
CREATE UNIQUE INDEX uq_telefone_ativo ON telefone_clinica(id_clinica,tipo) WHERE ativo;
ALTER TABLE clinica ALTER COLUMN alvara_funcionamento TYPE text;
ALTER TABLE clinica ALTER COLUMN licenca_sanitaria TYPE text;
-- alvara_localizacao permanece opcional; a tela envia um unico campo combinado.

-- Convenio pertence a clinica da sessao (a tela nao envia clinicaId).
ALTER TABLE convenio ALTER COLUMN cnpj SET NOT NULL;
ALTER TABLE convenio ADD CONSTRAINT uq_convenio_cnpj_clinica UNIQUE(id_clinica,cnpj);
ALTER TABLE convenio ADD CONSTRAINT uq_convenio_clinica UNIQUE(id_convenio,id_clinica);

-- Paciente: clinica derivada do medico; convenio unico atual + historico.
ALTER TABLE paciente ADD COLUMN id_clinica bigint NOT NULL REFERENCES clinica;
ALTER TABLE paciente ADD COLUMN id_medico bigint NOT NULL REFERENCES colaborador;
ALTER TABLE paciente ADD COLUMN id_especialidade bigint NOT NULL REFERENCES especialidade;
ALTER TABLE paciente ALTER COLUMN cpf SET NOT NULL;
ALTER TABLE paciente ALTER COLUMN data_nascimento SET NOT NULL;
ALTER TABLE paciente ALTER COLUMN telefone SET NOT NULL;
ALTER TABLE paciente ADD CONSTRAINT uq_paciente_clinica UNIQUE(id_paciente,id_clinica);
ALTER TABLE paciente ADD CONSTRAINT fk_paciente_medico_clinica FOREIGN KEY(id_medico,id_clinica) REFERENCES colaborador(id_colaborador,id_clinica);
CREATE UNIQUE INDEX uq_paciente_convenio_ativo ON paciente_convenio(id_paciente) WHERE ativo;
-- Evita duplicar convenio atual no prontuario: consultar paciente_convenio.
ALTER TABLE prontuario DROP COLUMN id_convenio;
ALTER TABLE prontuario ADD CONSTRAINT uq_prontuario_paciente UNIQUE(id_prontuario,id_paciente);
CREATE FUNCTION criar_prontuario_paciente() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  INSERT INTO prontuario(id_paciente) VALUES (NEW.id_paciente);
  RETURN NEW;
END $$;
CREATE TRIGGER tr_paciente_prontuario AFTER INSERT ON paciente FOR EACH ROW EXECUTE FUNCTION criar_prontuario_paciente();

-- Agenda: recepcao e conflitos de horarios.
ALTER TABLE agendamento ADD COLUMN data_hora_recepcao timestamp;
ALTER TABLE agendamento ADD COLUMN id_usuario_recepcao bigint REFERENCES usuario;
ALTER TABLE agendamento ADD COLUMN data_inativacao timestamp;
ALTER TABLE agendamento DROP COLUMN atendimento_particular;
ALTER TABLE agendamento ALTER COLUMN id_clinica SET NOT NULL;
ALTER TABLE agendamento ALTER COLUMN id_setor SET NOT NULL;
ALTER TABLE agendamento ALTER COLUMN id_especialidade SET NOT NULL;
ALTER TABLE agendamento ADD CONSTRAINT fk_agenda_setor_clinica FOREIGN KEY(id_setor,id_clinica) REFERENCES setor(id_setor,id_clinica);
ALTER TABLE agendamento ADD CONSTRAINT fk_agenda_medico_clinica FOREIGN KEY(id_colaborador,id_clinica) REFERENCES colaborador(id_colaborador,id_clinica);
ALTER TABLE agendamento ADD CONSTRAINT fk_agenda_paciente_clinica FOREIGN KEY(id_paciente,id_clinica) REFERENCES paciente(id_paciente,id_clinica);
ALTER TABLE agendamento ADD CONSTRAINT fk_agenda_convenio_clinica FOREIGN KEY(id_convenio,id_clinica) REFERENCES convenio(id_convenio,id_clinica);
ALTER TABLE agendamento ADD CONSTRAINT ck_recepcao CHECK((data_hora_recepcao IS NULL) = (id_usuario_recepcao IS NULL));
ALTER TABLE agendamento ADD CONSTRAINT uq_agenda_contexto UNIQUE(id_agendamento,id_paciente,id_colaborador);
CREATE UNIQUE INDEX uq_agenda_medico_horario ON agendamento(id_colaborador,data_consulta,hora_consulta) WHERE status IN ('AGENDADO','FINALIZADO');
CREATE UNIQUE INDEX uq_agenda_paciente_horario ON agendamento(id_paciente,data_consulta,hora_consulta) WHERE status IN ('AGENDADO','FINALIZADO');
CREATE INDEX ix_agenda_clinica_data ON agendamento(id_clinica,data_consulta);

-- Atendimento pode aguardar inicio apos a recepcao. Estado clinico vem das datas.
ALTER TABLE atendimento ALTER COLUMN data_hora_inicio DROP NOT NULL;
ALTER TABLE atendimento DROP CONSTRAINT ck_atendimento_status;
ALTER TABLE atendimento ALTER COLUMN status SET DEFAULT 'ATIVO';
ALTER TABLE atendimento ADD CONSTRAINT ck_atendimento_status CHECK(status IN ('ATIVO','FINALIZADO','CANCELADO'));
ALTER TABLE atendimento ADD COLUMN data_hora_recepcao timestamp;
ALTER TABLE atendimento ADD COLUMN especialidade text NOT NULL;
ALTER TABLE atendimento ADD COLUMN convenio_nome text NOT NULL DEFAULT 'Particular';
ALTER TABLE atendimento ADD COLUMN internado boolean NOT NULL DEFAULT false;
ALTER TABLE atendimento ADD COLUMN id_clinica bigint NOT NULL REFERENCES clinica;
ALTER TABLE atendimento ADD CONSTRAINT uq_atendimento_agendamento UNIQUE(id_agendamento);
ALTER TABLE atendimento ADD CONSTRAINT fk_at_prontuario_paciente FOREIGN KEY(id_prontuario,id_paciente) REFERENCES prontuario(id_prontuario,id_paciente);
ALTER TABLE atendimento ADD CONSTRAINT fk_at_agenda_contexto FOREIGN KEY(id_agendamento,id_paciente,id_colaborador) REFERENCES agendamento(id_agendamento,id_paciente,id_colaborador);
ALTER TABLE atendimento ADD CONSTRAINT fk_at_paciente_clinica FOREIGN KEY(id_paciente,id_clinica) REFERENCES paciente(id_paciente,id_clinica);
ALTER TABLE atendimento ADD CONSTRAINT fk_at_colaborador_clinica FOREIGN KEY(id_colaborador,id_clinica) REFERENCES colaborador(id_colaborador,id_clinica);
ALTER TABLE atendimento ADD CONSTRAINT ck_at_datas CHECK(data_hora_encerramento IS NULL OR (data_hora_inicio IS NOT NULL AND data_hora_encerramento >= data_hora_inicio));
ALTER TABLE atendimento ADD CONSTRAINT ck_at_encerrado CHECK((status='FINALIZADO') = (data_hora_encerramento IS NOT NULL));
ALTER TABLE atendimento ADD CONSTRAINT ck_at_final_campos CHECK(status <> 'FINALIZADO' OR (coalesce(btrim(sintomas),'') <> '' AND coalesce(btrim(diagnostico),'') <> '' AND coalesce(btrim(tratamento),'') <> ''));
CREATE INDEX ix_at_prontuario ON atendimento(id_prontuario,data_hora_inicio DESC);
CREATE INDEX ix_at_colaborador ON atendimento(id_colaborador,data_hora_encerramento);
-- Prescricao livre: o datalist nao exige medicamento cadastrado nem quantidade.
ALTER TABLE atendimento_medicamento ALTER COLUMN id_medicamento DROP NOT NULL;
ALTER TABLE atendimento_medicamento ALTER COLUMN quantidade DROP NOT NULL;
ALTER TABLE atendimento_medicamento ADD COLUMN medicacao text NOT NULL CHECK(btrim(medicacao)<>'');
ALTER TABLE atendimento_medicamento ADD COLUMN ordem integer NOT NULL DEFAULT 0 CHECK(ordem>=0);
ALTER TABLE atendimento_medicamento ALTER COLUMN dosagem TYPE text;
ALTER TABLE atendimento_medicamento ALTER COLUMN dosagem SET NOT NULL;
ALTER TABLE atendimento_medicamento ADD CONSTRAINT ck_dosagem CHECK(btrim(dosagem)<>'');
CREATE UNIQUE INDEX uq_orientacao_ativa ON orientacao_enfermagem(id_atendimento) WHERE status='ATIVO';

-- Medicao de estoque: saldo unico em estoque; minimo somente em medicamento.
ALTER TABLE estoque DROP COLUMN quantidade_minima;
ALTER TABLE medicamento ADD COLUMN id_clinica bigint NOT NULL REFERENCES clinica;
ALTER TABLE medicamento ADD COLUMN data_inativacao timestamp;
ALTER TABLE medicamento ALTER COLUMN forma_armazenamento SET NOT NULL;
ALTER TABLE medicamento ADD CONSTRAINT ck_armazenamento CHECK(forma_armazenamento IN ('AMBIENTE','REFRIGERACAO'));
ALTER TABLE medicamento ALTER COLUMN data_validade SET NOT NULL;
ALTER TABLE medicamento ALTER COLUMN data_aquisicao SET NOT NULL;
ALTER TABLE medicamento ADD CONSTRAINT ck_med_datas CHECK(data_validade >= data_aquisicao);
CREATE FUNCTION criar_estoque_medicamento() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  INSERT INTO estoque(id_medicamento) VALUES(NEW.id_medicamento);
  RETURN NEW;
END $$;
CREATE TRIGGER tr_medicamento_estoque AFTER INSERT ON medicamento FOR EACH ROW EXECUTE FUNCTION criar_estoque_medicamento();

ALTER TABLE solicitacao_medicamento DROP CONSTRAINT ck_solicitacao_status;
ALTER TABLE solicitacao_medicamento ALTER COLUMN status SET DEFAULT 'PENDENTE';
ALTER TABLE solicitacao_medicamento ADD CONSTRAINT ck_solicitacao_status CHECK(status IN ('PENDENTE','APROVADA','REPROVADA','ENTREGUE'));
ALTER TABLE solicitacao_medicamento ADD COLUMN id_atendimento bigint REFERENCES atendimento;
ALTER TABLE solicitacao_medicamento ADD COLUMN data_hora_retirada timestamp;
ALTER TABLE solicitacao_medicamento ADD CONSTRAINT ck_sol_justificativa CHECK(btrim(justificativa)<>'');
ALTER TABLE solicitacao_medicamento ADD CONSTRAINT ck_sol_reprovacao CHECK(status<>'REPROVADA' OR coalesce(btrim(motivo_reprovacao),'')<>'');
ALTER TABLE solicitacao_medicamento ADD CONSTRAINT ck_sol_analise CHECK((status='PENDENTE' AND id_usuario_aprovador IS NULL AND data_aprovacao IS NULL) OR (status<>'PENDENTE' AND id_usuario_aprovador IS NOT NULL AND data_aprovacao IS NOT NULL));
ALTER TABLE solicitacao_medicamento ADD CONSTRAINT ck_sol_entrega CHECK((status='ENTREGUE' AND id_usuario_entregador IS NOT NULL AND data_hora_retirada IS NOT NULL) OR (status<>'ENTREGUE' AND id_usuario_entregador IS NULL AND data_hora_retirada IS NULL));
CREATE INDEX ix_sol_solicitante_status ON solicitacao_medicamento(id_colaborador_solicitante,status);

ALTER TABLE movimentacao_estoque DROP CONSTRAINT ck_movimentacao_tipo;
ALTER TABLE movimentacao_estoque ADD CONSTRAINT ck_movimentacao_tipo CHECK(tipo_movimentacao IN ('ENTRADA','SAIDA'));
ALTER TABLE movimentacao_estoque RENAME COLUMN id_usuario_entrega TO id_usuario_responsavel;
ALTER TABLE movimentacao_estoque ALTER COLUMN id_usuario_responsavel SET NOT NULL;
ALTER TABLE movimentacao_estoque ADD COLUMN id_solicitacao bigint UNIQUE REFERENCES solicitacao_medicamento;
ALTER TABLE movimentacao_estoque ADD COLUMN data_aquisicao date;
ALTER TABLE movimentacao_estoque ADD COLUMN data_validade date;
ALTER TABLE movimentacao_estoque ADD CONSTRAINT ck_mov_origem CHECK((tipo_movimentacao='ENTRADA' AND id_solicitacao IS NULL AND data_aquisicao IS NOT NULL AND data_validade IS NOT NULL AND data_validade>=data_aquisicao) OR (tipo_movimentacao='SAIDA' AND id_solicitacao IS NOT NULL));
CREATE INDEX ix_mov_med_data ON movimentacao_estoque(id_medicamento,data_hora DESC,id_movimentacao DESC);

-- Movimentos sao imutaveis; cada INSERT atualiza o saldo sob lock de linha.
-- O backend NAO deve decrementar/incrementar estoque separadamente.
CREATE FUNCTION aplicar_movimentacao() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE delta integer; s solicitacao_medicamento%ROWTYPE;
BEGIN
  IF TG_OP <> 'INSERT' THEN RAISE EXCEPTION 'Movimentacao e imutavel' USING ERRCODE='23514'; END IF;
  IF NEW.tipo_movimentacao='SAIDA' THEN
    SELECT * INTO s FROM solicitacao_medicamento WHERE id_solicitacao=NEW.id_solicitacao FOR UPDATE;
    IF NOT FOUND OR s.status<>'APROVADA' OR s.id_medicamento<>NEW.id_medicamento OR s.quantidade<>NEW.quantidade OR s.id_colaborador_solicitante IS DISTINCT FROM NEW.id_colaborador THEN
      RAISE EXCEPTION 'Saida exige solicitacao aprovada e dados correspondentes' USING ERRCODE='23514';
    END IF;
  END IF;
  delta := CASE WHEN NEW.tipo_movimentacao='ENTRADA' THEN NEW.quantidade ELSE -NEW.quantidade END;
  UPDATE estoque SET quantidade_atual=quantidade_atual+delta, ultima_atualizacao=CURRENT_TIMESTAMP
  WHERE id_medicamento=NEW.id_medicamento AND quantidade_atual+delta>=0
  RETURNING quantidade_atual INTO NEW.saldo_resultante;
  IF NOT FOUND THEN RAISE EXCEPTION 'Saldo insuficiente ou estoque inexistente' USING ERRCODE='23514'; END IF;
  IF NEW.tipo_movimentacao='ENTRADA' THEN
    UPDATE medicamento SET data_aquisicao=NEW.data_aquisicao,data_validade=NEW.data_validade WHERE id_medicamento=NEW.id_medicamento;
  ELSE
    UPDATE solicitacao_medicamento SET status='ENTREGUE',id_usuario_entregador=NEW.id_usuario_responsavel,data_hora_retirada=NEW.data_hora WHERE id_solicitacao=NEW.id_solicitacao;
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER tr_movimentacao BEFORE INSERT OR UPDATE OR DELETE ON movimentacao_estoque FOR EACH ROW EXECUTE FUNCTION aplicar_movimentacao();

-- Auditoria aceita IDs numericos e chaves textuais de relatorios.
ALTER TABLE log_auditoria ALTER COLUMN id_registro TYPE text USING id_registro::text;
ALTER TABLE log_auditoria DROP CONSTRAINT ck_log_resultado;
ALTER TABLE log_auditoria ADD CONSTRAINT ck_log_resultado CHECK(resultado IN ('SUCESSO','FALHA'));
ALTER TABLE log_auditoria ADD COLUMN usuario_identificacao text NOT NULL;
ALTER TABLE log_auditoria ADD COLUMN id_clinica bigint REFERENCES clinica;
CREATE INDEX ix_log_clinica_data ON log_auditoria(id_clinica,data_hora DESC);

-- Normalizar documentos no proprio banco para impedir duplicidade por mascara.
CREATE FUNCTION normalizar_documento() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF TG_ARGV[0]='cpf' THEN NEW.cpf:=regexp_replace(NEW.cpf,'[^0-9]','','g');
  ELSE NEW.cnpj:=regexp_replace(NEW.cnpj,'[^0-9]','','g'); END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER tr_paciente_cpf BEFORE INSERT OR UPDATE ON paciente FOR EACH ROW EXECUTE FUNCTION normalizar_documento('cpf');
CREATE TRIGGER tr_colaborador_cpf BEFORE INSERT OR UPDATE ON colaborador FOR EACH ROW EXECUTE FUNCTION normalizar_documento('cpf');
CREATE TRIGGER tr_clinica_cnpj BEFORE INSERT OR UPDATE ON clinica FOR EACH ROW EXECUTE FUNCTION normalizar_documento('cnpj');
CREATE TRIGGER tr_convenio_cnpj BEFORE INSERT OR UPDATE ON convenio FOR EACH ROW EXECUTE FUNCTION normalizar_documento('cnpj');
ALTER TABLE paciente ADD CONSTRAINT ck_paciente_cpf CHECK(cpf ~ '^[0-9]{11}$');
ALTER TABLE colaborador ADD CONSTRAINT ck_colaborador_cpf CHECK(cpf ~ '^[0-9]{11}$');
ALTER TABLE clinica ADD CONSTRAINT ck_clinica_cnpj CHECK(cnpj ~ '^[0-9]{14}$');
ALTER TABLE convenio ADD CONSTRAINT ck_convenio_cnpj CHECK(cnpj ~ '^[0-9]{14}$');

-- Catalogos tecnicos: nenhum usuario/paciente/senha real e importado.
INSERT INTO perfil(nome,descricao) VALUES
('ADMINISTRADOR','Cadastros administrativos, auditoria e relatorio geral'),
('COLABORADOR','Atendimentos, prontuarios e solicitacoes proprias'),
('USUARIO','Recepcao, pacientes, agenda e farmacia');
INSERT INTO funcao(nome) VALUES ('MEDICO'),('ENFERMEIRO'),('FARMACEUTICO'),('FONOAUDIOLOGO'),('NUTRICIONISTA'),('FISIOTERAPEUTA'),('PSICOLOGO'),('ASSISTENTE_SOCIAL'),('ADMINISTRADOR'),('ATENDENTE'),('VIGILANCIA'),('TECNICO'),('AUXILIAR_ENFERMAGEM');
INSERT INTO tipo_atendimento(nome) VALUES ('URGENCIA'),('EMERGENCIA'),('CONSULTA'),('REVISAO');
INSERT INTO especialidade(nome) VALUES ('Clínica geral'),('Pediatria');

COMMENT ON COLUMN atendimento.especialidade IS 'Snapshot da especialidade na abertura do atendimento';
COMMENT ON COLUMN atendimento.convenio_nome IS 'Snapshot do convenio na abertura; Particular se ausente';
COMMENT ON COLUMN usuario.senha_hash IS 'Hash gerado/verificado no backend; nunca retornar na API';
COMMENT ON COLUMN medicamento.data_validade IS 'Validade da ultima entrada, conforme front atual; nao ha controle de lotes';
COMMENT ON COLUMN setor.id_responsavel IS 'Nulo somente durante bootstrap; obrigatorio pela API normal';

-- Dados de teste para login e uso inicial do sistema.
-- As senhas sao geradas com BCrypt via pgcrypto.
COMMIT;
