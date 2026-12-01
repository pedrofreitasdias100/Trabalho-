"""Teste real pela Gateway. Requer conjunto ativo; cria dados de demonstração únicos.

Execute: python scripts/teste_integracao.py
Usa apenas a biblioteca padrão. Nunca imprime senha, hash ou JWT.
"""
from __future__ import annotations

import base64
import datetime as dt
import hashlib
import hmac
import json
import os
from pathlib import Path
import secrets
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

ROOT = Path(__file__).resolve().parents[1]
ENV = {}
if (ROOT / '.env').exists():
    for line in (ROOT / '.env').read_text(encoding='utf-8-sig').splitlines():
        if line.strip() and not line.lstrip().startswith('#') and '=' in line:
            key, value = line.split('=', 1)
            ENV[key.strip()] = value.strip().strip('"').strip("'")
ENV.update(os.environ)
BASE = ENV.get('GATEWAY_URL', 'http://127.0.0.1:8080').rstrip('/')
CHECKS = []
RUN = secrets.token_hex(5)


def check(condition, label):
    if not condition:
        raise AssertionError(label)
    CHECKS.append({'teste': label, 'resultado': 'PASSOU'})
    print('OK  ' + label, flush=True)


def request(method, path, body=None, token=None, status=(200,), label=None, form=None):
    headers = {'Accept': 'application/json'}
    if token:
        headers['Authorization'] = 'Bearer ' + token
    data = None
    if form is not None:
        data = urllib.parse.urlencode(form).encode()
        headers['Content-Type'] = 'application/x-www-form-urlencoded'
    elif body is not None:
        data = json.dumps(body).encode()
        headers['Content-Type'] = 'application/json'
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        res = urllib.request.urlopen(req, timeout=25)
    except urllib.error.HTTPError as e:
        res = e
    raw = res.read().decode('utf-8')
    check(res.status in status, label or f'{method} {path}: esperado {status}, recebido {res.status}')
    value = json.loads(raw) if raw else None
    return value, {k.lower(): v for k, v in res.headers.items()}


def login(email, password):
    result, _ = request('POST', '/api/auth/login', form={'email': email, 'senha': password},
                        label='Login de usuário ativo')
    check(bool(result.get('token')), 'Login emite JWT')
    return result['token']


def signed_token(secret, **claims):
    def encode(value):
        return base64.urlsafe_b64encode(json.dumps(value, separators=(',', ':')).encode()).rstrip(b'=')
    data = encode({'alg': 'HS256', 'typ': 'JWT'}) + b'.' + encode(claims)
    sig = hmac.new(secret.encode(), data, hashlib.sha256).digest()
    return (data + b'.' + base64.urlsafe_b64encode(sig).rstrip(b'=')).decode()


def run():
    # Aguarda registro dos serviços e o primeiro login, além da saúde do processo.
    deadline = time.monotonic() + 180
    required = {'USUARIO-SERVICE', 'PACIENTE-SERVICE', 'ATENDIMENTO-SERVICE', 'FARMACIA-SERVICE',
                'AUDITORIA-SERVICE', 'RELATORIO-SERVICE', 'COLABORADORES-SERVICE'}
    while True:
        try:
            req = urllib.request.Request(ENV.get('EUREKA_URL', 'http://127.0.0.1:8761') + '/eureka/apps',
                                         headers={'Accept': 'application/json'})
            with urllib.request.urlopen(req, timeout=5) as res:
                apps = json.load(res)['applications']['application']
            registered = {a['name'] for a in apps if any(i['status'] == 'UP' for i in a['instance'])}
            if required <= registered:
                break
        except (OSError, ValueError, KeyError, TypeError):
            pass
        if time.monotonic() >= deadline:
            raise AssertionError('Serviços não ficaram UP no Eureka em 180 segundos')
        time.sleep(3)
    check(True, 'Sete serviços de negócio registrados como UP no Eureka')
    request('GET', '/actuator/health', label='Gateway saudável')
    for path in ['/api/pacientes', '/api/prontuarios', '/api/agendamentos', '/api/atendimentos',
                 '/api/medicamentos', '/api/colaboradores', '/api/relatorios', '/api/auditorias', '/api/usuario/1']:
        request('GET', path, status=(401,), label=path + ' exige autenticação')
    request('POST', '/api/auth/login', form={'email': 'naoexiste@teste.local', 'senha': 'incorreta'}, status=(401,), label='Login inválido retorna 401')
    admin = login(ENV.get('DEMO_ADMIN_EMAIL', 'admin@clinica.local'), ENV['DEMO_ADMIN_PASSWORD'])
    profiles, _ = request('GET', '/api/usuario/perfis', token=admin)
    roles = {p['nomePerfil']: p['id'] for p in profiles}
    check({'ADMINISTRADOR', 'USUARIO', 'COLABORADOR'} <= roles.keys(), 'Três perfis inicializados no banco vazio')
    password = 'Teste-' + secrets.token_hex(8)
    users = {}
    tokens = {}
    for role in ['USUARIO', 'COLABORADOR']:
        email = role.lower() + '-' + RUN + '@teste.local'
        usuario, headers = request('POST', '/api/usuario', {
            'nome': role + ' integração ' + RUN, 'email': email, 'senha': password,
            'idClinica': 1, 'perfilId': roles[role], 'status': True}, admin, status=(200, 201))
        check('senha' not in usuario, 'Resposta de usuário não expõe hash de senha')
        check(headers.get('x-auditoria-status') == 'registrada', 'Criação de usuário auditada automaticamente')
        users[role] = usuario
        tokens[role] = login(email, password)
    request('GET', '/api/usuario/perfis', token=tokens['USUARIO'], status=(403,), label='Recepção não administra usuários')
    request('GET', '/api/pacientes', token='token.invalido.assinatura', status=(401,), label='JWT adulterado rejeitado')
    if ENV.get('JWT_SECRET'):
        expired = signed_token(ENV['JWT_SECRET'], iss='clinica-backend', sub='1', perfilNome='ADMINISTRADOR', exp=int(time.time())-3600)
        wrong_issuer = signed_token(ENV['JWT_SECRET'], iss='outro-emissor', sub='1', perfilNome='ADMINISTRADOR', exp=int(time.time())+3600)
        for route in ['/api/pacientes', '/api/agendamentos', '/api/medicamentos', '/api/auditorias', '/api/relatorios', '/api/colaboradores']:
            request('GET', route, token=expired, status=(401,), label=route + ' rejeita JWT expirado')
        request('GET', '/api/medicamentos', token=wrong_issuer, status=(401,), label='Emissor JWT incorreto rejeitado')

    colaborador, _ = request('POST', '/api/colaboradores', {'nome': 'Médico ' + RUN, 'cargo': 'MEDICO',
            'especialidade': 'Clínica geral', 'usuarioId': users['COLABORADOR']['id'], 'cpf': str(int(RUN,16)%100000000000).zfill(11), 'email': users['COLABORADOR']['email'], 'telefone': '71900000000', 'horarioTrabalho': '08:00 as 17:00', 'cargaHorariaSemanal': 40}, admin, status=(201,))
    cid = colaborador['id']
    request('POST', '/api/colaboradores', {'nome': 'Duplicado', 'cargo': 'MEDICO',
            'usuarioId': users['COLABORADOR']['id'], 'cpf': colaborador['cpf'], 'email': users['COLABORADOR']['email'], 'telefone': '71900000000', 'horarioTrabalho': '08:00 as 17:00', 'cargaHorariaSemanal': 40}, admin, status=(409,), label='Vínculo duplicado de colaborador retorna 409')
    request('POST', '/api/colaboradores', {'nome': 'Negado', 'cargo': 'MEDICO'}, tokens['USUARIO'], status=(403,), label='Recepção não cadastra colaboradores')
    paciente, _ = request('POST', '/api/pacientes', {'nomeCompleto': 'Paciente integração ' + RUN,
            'cpf': str(int(RUN, 16)).zfill(11)[-11:], 'dataNascimento': '1995-06-15', 'telefone': '71900000001', 'medicoId': cid}, tokens['USUARIO'], status=(201,))
    pid = paciente['id']
    prontuarios, _ = request('GET', f'/api/prontuarios?pacienteId={pid}', token=admin)
    check(len(prontuarios) == 1 and prontuarios[0]['idPaciente'] == pid, 'Paciente cria prontuário automaticamente')
    rid = prontuarios[0]['id']
    duplicado = {'nomeCompleto': 'Paciente duplicado', 'cpf': paciente['cpf'], 'dataNascimento': '1995-06-15', 'telefone': '71900000001', 'medicoId': cid}
    request('POST', '/api/pacientes', duplicado, tokens['USUARIO'], status=(409,), label='CPF duplicado é bloqueado pelo banco PostgreSQL')
    request('POST', '/api/pacientes', {**duplicado, 'cpf': 'invalido'}, tokens['USUARIO'], status=(400,), label='CPF inválido retorna 400 antes da persistência')
    agendamento_body = {'pacienteId': pid, 'colaboradorId': cid,
            'dataConsulta': str(dt.date.today() + dt.timedelta(days=1)), 'horaConsulta': '10:30:00',
            'clinicaId': paciente['clinicaId'], 'atendimentoParticular': True}
    request('POST', '/api/agendamentos', {**agendamento_body, 'pacienteId': 999999999}, tokens['USUARIO'], status=(400,), label='Agendamento rejeita paciente inexistente consultando o serviço real')
    agendamento, _ = request('POST', '/api/agendamentos', agendamento_body, tokens['USUARIO'], status=(201,))
    aid = agendamento['id']
    atendimento, _ = request('POST', f'/api/agendamentos/{aid}/recepcao', token=tokens['USUARIO'])
    check(atendimento['prontuarioId'] == rid, 'Recepção usa prontuário retornado pelo serviço de pacientes')
    request('POST', f'/api/agendamentos/{aid}/recepcao', token=tokens['USUARIO'], status=(400,), label='Recepção duplicada bloqueada')
    atid = atendimento['id']
    request('PUT', f'/api/atendimentos/{atid}', {'sintomas': 'Teste de integração', 'diagnostico': 'Demonstração', 'tratamento': 'Acompanhamento'}, tokens['COLABORADOR'])
    request('PATCH', f'/api/atendimentos/{atid}/encerrar', token=tokens['USUARIO'], status=(403,), label='Recepção não encerra atendimento clínico')
    finalizado, _ = request('PATCH', f'/api/atendimentos/{atid}/encerrar', token=tokens['COLABORADOR'])
    check(finalizado['status'] == 'FINALIZADO', 'Médico encerra atendimento')
    agendamento, _ = request('GET', f'/api/agendamentos/{aid}', token=admin)
    check(agendamento['status'] == 'FINALIZADO', 'Encerramento finaliza agendamento vinculado')

    medicamento_body = {'nome': 'Medicamento ' + RUN, 'descricao': 'Demonstração', 'dosagem': '500 mg',
            'estoqueMinimo': 5, 'formaArmazenamento': 'AMBIENTE', 'validade': str(dt.date.today() + dt.timedelta(days=365))}
    medicamento, _ = request('POST', '/api/medicamentos', medicamento_body, tokens['COLABORADOR'], status=(201,))
    mid = medicamento['id']
    entrada, _ = request('POST', f'/api/medicamentos/{mid}/entrada', {'quantidade': 10}, tokens['COLABORADOR'])
    check(entrada['quantidade'] == 10, 'Entrada aumenta estoque')
    saida, headers = request('POST', f'/api/medicamentos/{mid}/saida', {'quantidade': 6}, tokens['COLABORADOR'])
    check(saida['quantidade'] == 4, 'Saída reduz estoque')
    check(headers.get('x-auditoria-status') == 'registrada', 'Saída de estoque gera auditoria sem chamada manual')
    request('POST', f'/api/medicamentos/{mid}/saida', {'quantidade': 99}, tokens['COLABORADOR'], status=(409,), label='Estoque insuficiente retorna 409')
    request('POST', f'/api/medicamentos/{mid}/entrada', {'quantidade': 0}, tokens['COLABORADOR'], status=(400,), label='Movimentação inválida retorna 400')
    request('POST', f'/api/medicamentos/{mid}/entrada', {'quantidade': 1}, tokens['USUARIO'], status=(403,), label='Recepção não altera estoque')
    baixo, _ = request('GET', '/api/medicamentos/estoque-baixo', token=tokens['USUARIO'])
    check(any(m['id'] == mid for m in baixo), 'Medicamento aparece no estoque baixo')
    for tipo, route in [('pacientes', '/api/pacientes'), ('atendimentos', '/api/atendimentos'),
                        ('medicamentos', '/api/medicamentos'), ('colaboradores', '/api/colaboradores')]:
        items, _ = request('GET', route, token=admin)
        relatorio, _ = request('POST', '/api/relatorios/' + tipo, token=admin, status=(201,))
        check(relatorio['total'] == len(items), 'Relatório de ' + tipo + ' consulta e conta dados reais pelo Eureka')
    request('POST', '/api/relatorios/invalido', token=admin, status=(400,), label='Tipo de relatório inválido retorna 400')
    request('POST', '/api/relatorios/medicamentos?inicio=2020-01-01', token=admin, status=(400,), label='Período não suportado no relatório retorna 400')
    request('POST', '/api/relatorios/pacientes?inicio=2030-01-01&fim=2020-01-01', token=admin, status=(400,), label='Intervalo invertido retorna 400')
    request('GET', '/api/relatorios', token=tokens['COLABORADOR'], status=(403,), label='Somente administrador consulta relatórios')
    auditorias, _ = request('GET', '/api/auditorias?servico=farmacia&entidade=medicamentos&size=200', token=admin)
    check(any(a['entidadeId'] == mid and a['usuarioId'] == users['COLABORADOR']['id']
              and a['perfil'] == 'COLABORADOR' for a in auditorias['content']), 'Auditoria identifica usuário e perfil do JWT original')
    request('GET', '/api/auditorias', token=tokens['USUARIO'], status=(403,), label='Auditorias são restritas ao administrador')
    audit_id = auditorias['content'][0]['id']
    request('DELETE', f'/api/auditorias/{audit_id}', token=admin, status=(403,), label='Registro de auditoria é imutável')
    request('PATCH', f'/api/colaboradores/{cid}/status?ativo=false', token=admin)
    request('POST', '/api/agendamentos', agendamento_body, tokens['USUARIO'], status=(409,), label='Colaborador inativo não recebe agendamento')
    request('PATCH', f'/api/pacientes/{pid}/inativar', {'motivo': 'Fim do teste ' + RUN}, tokens['USUARIO'])
    prontuarios, _ = request('GET', f'/api/prontuarios?pacienteId={pid}', token=admin)
    check(prontuarios[0]['status'] == 'INATIVO', 'Inativação de paciente inativa prontuário')
    request('PATCH', f'/api/medicamentos/{mid}/inativar', token=tokens['COLABORADOR'])
    request('POST', f'/api/medicamentos/{mid}/entrada', {'quantidade': 1}, tokens['COLABORADOR'], status=(409,), label='Medicamento inativo bloqueia movimentação')
    request('PATCH', f"/api/usuario/{users['USUARIO']['id']}/status", False, admin)
    request('POST', '/api/auth/login', form={'email': users['USUARIO']['email'], 'senha': password}, status=(401,), label='Usuário inativo não faz login')


if __name__ == '__main__':
    started = dt.datetime.now(dt.timezone.utc).isoformat()
    success = False
    try:
        run()
        success = True
    except Exception as exc:
        print('FALHA: ' + str(exc), file=sys.stderr, flush=True)
        CHECKS.append({'teste': str(exc), 'resultado': 'FALHOU'})
    finally:
        out = ROOT / 'logs' / 'resultado-integracao.json'
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(json.dumps({'inicio': started, 'gateway': BASE, 'sucesso': success, 'verificacoes': CHECKS}, ensure_ascii=False, indent=2), encoding='utf-8')
        print(f'{len(CHECKS)} verificações. Evidência: {out}', flush=True)
    sys.exit(0 if success else 1)
