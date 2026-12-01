"""Teste local: recria contêineres, preserva volumes e simula falhas controladas.

Execute após teste_integracao.py: python scripts/teste_operacao.py
Interrompe temporariamente a aplicação do Compose desta pasta.
"""
from pathlib import Path
import json
import shutil
import subprocess
import sys
import time

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'scripts'))
import teste_integracao as t

DOCKER = shutil.which('docker') or r'C:\Program Files\Docker\Docker\resources\bin\docker.exe'
RESULTS = []

def compose(*args):
    print('Docker Compose: ' + ' '.join(args), flush=True)
    result = subprocess.run([DOCKER, 'compose', *args], cwd=ROOT, text=True,
                            stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=420)
    if result.returncode:
        raise RuntimeError(result.stdout[-3000:])
    print(result.stdout[-1500:], flush=True)

def check(condition, label):
    if not condition:
        raise AssertionError(label)
    RESULTS.append({'teste': label, 'resultado': 'PASSOU'})
    print('OK  ' + label, flush=True)

def get(path, token):
    return t.request('GET', path, token=token)[0]

def wait_registration():
    import urllib.request
    deadline = time.monotonic() + 120
    while time.monotonic() < deadline:
        req = urllib.request.Request('http://localhost:8761/eureka/apps', headers={'Accept': 'application/json'})
        try:
            with urllib.request.urlopen(req, timeout=5) as res:
                apps = json.load(res)['applications']['application']
            if len([a for a in apps if any(i['status'] == 'UP' for i in a['instance'])]) >= 8:
                time.sleep(6)  # Clientes Eureka atualizam em 5 segundos.
                return
        except (OSError, ValueError, KeyError):
            pass
        time.sleep(3)
    raise AssertionError('Serviços não voltaram ao Eureka')


def wait_route(path, token):
    """Espera uma leitura pela Gateway; não repete gravações após falhas."""
    import urllib.request
    deadline = time.monotonic() + 120
    while time.monotonic() < deadline:
        req = urllib.request.Request(t.BASE + path, headers={'Authorization': 'Bearer ' + token})
        try:
            with urllib.request.urlopen(req, timeout=10) as res:
                if res.status == 200:
                    return
        except OSError:
            pass
        time.sleep(3)
    raise AssertionError('Rota não voltou a responder: ' + path)

def run():
    admin = t.login(t.ENV.get('DEMO_ADMIN_EMAIL', 'admin@clinica.local'), t.ENV['DEMO_ADMIN_PASSWORD'])
    routes = ['/api/pacientes', '/api/prontuarios', '/api/agendamentos', '/api/atendimentos',
              '/api/medicamentos', '/api/colaboradores', '/api/relatorios', '/api/usuario/clinica/1']
    before = {path: sorted(item['id'] for item in get(path, admin)) for path in routes}
    before_audit = get('/api/auditorias?size=1', admin)['totalElements']
    compose('down', '--timeout', '30')
    compose('up', '-d', '--wait', '--wait-timeout', '300')
    wait_registration()
    admin = t.login(t.ENV.get('DEMO_ADMIN_EMAIL', 'admin@clinica.local'), t.ENV['DEMO_ADMIN_PASSWORD'])
    for path in routes:
        after = sorted(item['id'] for item in get(path, admin))
        check(before[path] == after, 'Recriar contêineres preserva os IDs de ' + path)
    check(get('/api/auditorias?size=1', admin)['totalElements'] == before_audit,
          'Recriar contêineres preserva todas as auditorias e não duplica bootstrap')

    count = len(get('/api/relatorios', admin))
    compose('stop', 'farmacia')
    try:
        t.request('POST', '/api/relatorios/medicamentos', token=admin, status=(502, 503),
                  label='Relatório informa indisponibilidade da Farmácia')
        check(len(get('/api/relatorios', admin)) == count, 'Falha de consulta não persiste relatório falso')
    finally:
        compose('up', '-d', '--wait', '--wait-timeout', '180', 'farmacia')
        wait_route('/api/medicamentos', admin)

    medicamento, _ = t.request('POST', '/api/medicamentos', {
        'nome': 'Teste de falha de auditoria ' + t.RUN, 'dosagem': '10 mg',
        'estoqueMinimo': 1, 'formaArmazenamento': 'AMBIENTE', 'validade': '2030-12-31'}, admin, status=(201,))
    mid = medicamento['id']
    compose('stop', 'auditoria')
    try:
        result, headers = t.request('POST', f'/api/medicamentos/{mid}/entrada', {'quantidade': 2}, admin)
        check(result['quantidade'] == 2, 'Falha de Auditoria preserva a movimentação confirmada')
        check(headers.get('x-auditoria-status') == 'falha', 'Gateway sinaliza falha de Auditoria no cabeçalho')
    finally:
        compose('up', '-d', '--wait', '--wait-timeout', '180', 'auditoria')
        wait_route('/api/auditorias?size=1', admin)
    result, headers = t.request('POST', f'/api/medicamentos/{mid}/entrada', {'quantidade': 1}, admin)
    check(result['quantidade'] == 3 and headers.get('x-auditoria-status') == 'registrada',
          'Auditoria volta a registrar após recuperar o serviço')
    compose('stop', 'db')
    try:
        t.request('GET', '/api/medicamentos', token=admin, status=(503,), label='Serviço informa indisponibilidade do PostgreSQL compartilhado')
    finally:
        compose('up', '-d', '--wait', '--wait-timeout', '180', 'db')
        compose('up', '-d', '--wait', '--wait-timeout', '180')
    check(get(f'/api/medicamentos/{mid}', admin)['quantidade'] == 3, 'Saldo permanece correto após reiniciar o PostgreSQL')
    urls=set()
    for service in ['usuario','paciente','atendimento','farmacia','auditoria','relatorio','colaboradores']:
        container=subprocess.check_output([DOCKER,'compose','ps','-q',service],cwd=ROOT,text=True).strip()
        variables=json.loads(subprocess.check_output([DOCKER,'inspect','--format','{{json .Config.Env}}',container],text=True))
        values=dict(v.split('=',1) for v in variables if '=' in v)
        urls.add(values['SPRING_DATASOURCE_URL'])
    check(urls == {'jdbc:postgresql://db:5432/clinica_db'}, 'Sete serviços conectados ao mesmo banco PostgreSQL')
    query="select json_build_object('tabelas',(select count(*) from information_schema.tables where table_schema='public'),'prontuarios',(select count(*) from prontuario),'movimentos',(select count(*) from movimentacao_estoque),'auditorias',(select count(*) from log_auditoria),'relatorios',(select count(*) from relatorio),'perfis_usuarios',(select count(*) from usuario_perfil));"
    data=json.loads(subprocess.check_output([DOCKER,'compose','exec','-T','db','psql','-U','clinica','-d','clinica_db','-Atc',query],cwd=ROOT,text=True))
    check(data['tabelas'] == 28 and data['movimentos'] >= 4 and data['auditorias'] > 0 and data['relatorios'] >= 4, 'Dados dos serviços persistidos no modelo relacional único')
    response = subprocess.run([DOCKER, 'compose', 'ps', '--format', 'json'], cwd=ROOT,
                               capture_output=True, text=True, check=True).stdout
    containers = [json.loads(line) for line in response.splitlines() if line.strip()]
    check(len(containers) == 10 and all(c.get('Health') == 'healthy' for c in containers),
          'Dez contêineres saudáveis ao terminar os testes')

if __name__ == '__main__':
    success = False
    try:
        run()
        success = True
    except Exception as exc:
        print('FALHA: ' + str(exc), flush=True)
        RESULTS.append({'teste': str(exc), 'resultado': 'FALHOU'})
    finally:
        (ROOT / 'logs').mkdir(exist_ok=True)
        (ROOT / 'logs/resultado-operacao.json').write_text(json.dumps({'sucesso': success,
            'verificacoes': RESULTS, 'requisicoes': t.CHECKS}, ensure_ascii=False, indent=2), encoding='utf-8')
    sys.exit(0 if success else 1)
