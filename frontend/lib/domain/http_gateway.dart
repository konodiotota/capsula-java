import 'dart:convert';

import 'package:http/http.dart' as http;

import 'capsula_gateway.dart';
import 'models.dart';

/// Implementação HTTP real de [CapsulaGateway] contra o backend Capsula.
///
/// Toda requisição autenticada envia o header `Authorization: Bearer <token>`.
/// O token é obtido de [Sessao.accessToken] e injetado na construção.
class HttpCapsulaGateway implements CapsulaGateway {
  HttpCapsulaGateway({
    required this.baseUrl,
    required this.accessToken,
    http.Client? client,
  }) : _client = client ?? http.Client();

  /// URL base da API (ex.: `http://localhost:8080`).
  final String baseUrl;

  /// Token JWT de acesso. Deve ser atualizado sempre que o usuário logar.
  String accessToken;

  final http.Client _client;

  Uri _uri(String caminho) => Uri.parse('$baseUrl$caminho');

  Map<String, String> _headersAutenticados() => {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
        'Authorization': 'Bearer $accessToken',
      };

  Map<String, String> _headersComuns() => {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
      };

  /// Lança [FalhaApi] quando a resposta não é de sucesso.
  void _verificarSucesso(http.Response resposta, String operacao) {
    if (resposta.statusCode >= 200 && resposta.statusCode < 300) return;
    final corpo = _decodificarErro(resposta.body);
    final mensagem = corpo != null && corpo['mensagem'] != null
        ? corpo['mensagem'] as String
        : resposta.body;
    throw FalhaApi('$operacao falhou (${resposta.statusCode}): $mensagem');
  }

  /// Executa [acao] convertendo exceções de rede/parsing em [FalhaApi] para
  /// que o erro seja apresentado ao usuário em vez de uma mensagem genérica.
  Future<T> _executar<T>(Future<T> Function() acao, String operacao) async {
    try {
      return await acao();
    } on FalhaApi {
      rethrow;
    } catch (e) {
      throw FalhaApi('$operacao falhou: ${e.toString()}');
    }
  }

  dynamic _decodificarCorpo(String corpo) {
    if (corpo.trim().isEmpty) return null;
    return jsonDecode(corpo);
  }

  Map<String, dynamic>? _decodificarErro(String corpo) {
    try {
      final dado = jsonDecode(corpo);
      if (dado is Map<String, dynamic>) return dado;
    } catch (_) {}
    return null;
  }

  // ---- Conta ----

  @override
  Future<ResultadoAutenticacao> entrar(Credenciais credenciais) async =>
      _executar<ResultadoAutenticacao>(() async {
        final resposta = await _client.post(
          _uri('/api/auth/login'),
          headers: _headersComuns(),
          body: jsonEncode({
            'email': credenciais.email,
            'senha': credenciais.senha,
          }),
        );
        if (resposta.statusCode >= 200 && resposta.statusCode < 300) {
          final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
          final usuarioDado = dado['usuario'] as Map<String, dynamic>;
          return ResultadoAutenticacao(
            usuario: Usuario(
              id: usuarioDado['id'] is int
                  ? usuarioDado['id']
                  : int.tryParse(usuarioDado['id'].toString()) ?? 0,
              nome: usuarioDado['nome'] ?? '',
              email: usuarioDado['email'],
              perfil: Perfil.fromApi(usuarioDado['perfil'] ?? 'CLIENTE'),
            ),
            accessToken: dado['accessToken'] ?? '',
            tokenType: dado['tokenType'] ?? 'Bearer',
            expiresIn: dado['expiresIn'] is int
                ? dado['expiresIn']
                : int.tryParse(dado['expiresIn'].toString()) ?? 900,
          );
        }
        final corpo = _decodificarErro(resposta.body);
        throw FalhaApi(
          corpo != null && corpo['mensagem'] != null
              ? 'Login falhou: ${corpo['mensagem']}'
              : 'Login falhou com status ${resposta.statusCode}.',
        );
      }, 'Login');

  @override
  Future<Usuario> cadastrar(NovoUsuario usuario) async => _executar<Usuario>(() async {
    final resposta = await _client.post(
      _uri('/api/auth/register'),
      headers: _headersComuns(),
      body: jsonEncode({
        'nome': usuario.nome,
        'email': usuario.email,
        'senha': usuario.senha,
      }),
    );
    if (resposta.statusCode >= 200 && resposta.statusCode < 300) {
      final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
      return Usuario(
        id: dado['id'] is int ? dado['id'] : int.tryParse(dado['id'].toString()) ?? 0,
        nome: dado['nome'] ?? '',
        email: dado['email'],
        perfil: Perfil.fromApi(dado['perfil'] ?? 'CLIENTE'),
      );
    }
    final corpo = _decodificarErro(resposta.body);
    throw FalhaApi(
      corpo != null && corpo['mensagem'] != null
          ? 'Cadastro falhou: ${corpo['mensagem']}'
          : 'Cadastro falhou com status ${resposta.statusCode}.',
    );
  }, 'Cadastro');

  @override
  Future<void> sair() async {
    // O backend é stateless (JWT); não há endpoint de logout.
    // O token simplesmente é descartado pelo cliente.
    accessToken = '';
  }

  @override
  void atualizarToken(String token) {
    accessToken = token;
  }

  // ---- Chamados ----

  @override
  Future<List<Chamado>> meusChamados() async => _executar<List<Chamado>>(() async {
    final resposta = await _client.get(
      _uri('/api/chamados/meus'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Meus chamados');
    final lista = _decodificarCorpo(resposta.body) as List<dynamic>;
    return lista.map((e) => _chamadoDeMapa(e as Map<String, dynamic>)).toList();
  }, 'Meus chamados');

  @override
  Future<List<Chamado>> chamadosDisponiveis() async => _executar<List<Chamado>>(() async {
    final resposta = await _client.get(
      _uri('/api/chamados/disponiveis'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Chamados disponíveis');
    final lista = _decodificarCorpo(resposta.body) as List<dynamic>;
    return lista.map((e) => _chamadoDeMapa(e as Map<String, dynamic>)).toList();
  }, 'Chamados disponíveis');

  @override
  Future<List<Chamado>> todosChamados() async => _executar<List<Chamado>>(() async {
    final resposta = await _client.get(
      _uri('/api/chamados/todos'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Todos os chamados');
    final lista = _decodificarCorpo(resposta.body) as List<dynamic>;
    return lista.map((e) => _chamadoDeMapa(e as Map<String, dynamic>)).toList();
  }, 'Todos os chamados');

  @override
  Future<Chamado> criarChamado(NovoChamado chamado) async => _executar<Chamado>(() async {
    final resposta = await _client.post(
      _uri('/api/chamados'),
      headers: _headersAutenticados(),
      body: jsonEncode({
        'descricao': chamado.descricao,
        'endereco': chamado.endereco,
      }),
    );
    _verificarSucesso(resposta, 'Criar chamado');
    final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
    return _chamadoDeMapa(dado);
  }, 'Criar chamado');

  @override
  Future<Chamado> aceitarChamado(int chamadoId) async => _executar<Chamado>(() async {
    final resposta = await _client.patch(
      _uri('/api/chamados/$chamadoId/aceitar'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Aceitar chamado');
    final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
    return _chamadoDeMapa(dado);
  }, 'Aceitar chamado');

  @override
  Future<Chamado> iniciarDeslocamento(int chamadoId) async => _executar<Chamado>(() async {
    final resposta = await _client.patch(
      _uri('/api/chamados/$chamadoId/deslocamento'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Iniciar deslocamento');
    final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
    return _chamadoDeMapa(dado);
  }, 'Iniciar deslocamento');

  @override
  Future<Chamado> iniciarAtendimento(int chamadoId) async => _executar<Chamado>(() async {
    final resposta = await _client.patch(
      _uri('/api/chamados/$chamadoId/atendimento'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Iniciar atendimento');
    final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
    return _chamadoDeMapa(dado);
  }, 'Iniciar atendimento');

  @override
  Future<Chamado> finalizarAtendimento(int chamadoId) async => _executar<Chamado>(() async {
    final resposta = await _client.patch(
      _uri('/api/chamados/$chamadoId/finalizar'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Finalizar atendimento');
    final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
    return _chamadoDeMapa(dado);
  }, 'Finalizar atendimento');

  @override
  Future<Chamado> cancelarChamado(int chamadoId) async => _executar<Chamado>(() async {
    final resposta = await _client.patch(
      _uri('/api/chamados/$chamadoId/cancelar'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Cancelar chamado');
    final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
    return _chamadoDeMapa(dado);
  }, 'Cancelar chamado');

  @override
  Future<List<HistoricoChamado>> historico(int chamadoId) async =>
      _executar<List<HistoricoChamado>>(() async {
        final resposta = await _client.get(
          _uri('/api/historico/chamado/$chamadoId'),
          headers: _headersAutenticados(),
        );
        _verificarSucesso(resposta, 'Histórico do chamado');
        final lista = _decodificarCorpo(resposta.body) as List<dynamic>;
        return lista.map((e) => _historicoDeMapa(e as Map<String, dynamic>)).toList();
      }, 'Histórico do chamado');

  // ---- Conversas ----

  @override
  Future<List<Chat>> meusChats() async => _executar<List<Chat>>(() async {
    final resposta = await _client.get(
      _uri('/api/chats/meus'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Minhas conversas');
    final lista = _decodificarCorpo(resposta.body) as List<dynamic>;
    return lista.map((e) => _chatDeMapa(e as Map<String, dynamic>)).toList();
  }, 'Minhas conversas');

  @override
  Future<Chat> abrirChat(int chamadoId) async => _executar<Chat>(() async {
    final resposta = await _client.get(
      _uri('/api/chats/chamados/$chamadoId'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Abrir conversa');
    final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
    return _chatDeMapa(dado);
  }, 'Abrir conversa');

  @override
  Future<List<Mensagem>> mensagens(int chatId) async => _executar<List<Mensagem>>(() async {
    final resposta = await _client.get(
      _uri('/api/mensagens/chamado/$chatId'),
      headers: _headersAutenticados(),
    );
    _verificarSucesso(resposta, 'Mensagens');
    final lista = _decodificarCorpo(resposta.body) as List<dynamic>;
    return lista.map((e) => _mensagemDeMapa(e as Map<String, dynamic>)).toList();
  }, 'Mensagens');

  @override
  Future<Mensagem> enviarMensagem(int chatId, String conteudo) async =>
      _executar<Mensagem>(() async {
        // O backend expõe envio de mensagens por chamado, não por chat.
        // Usamos o chatId como chamadoId conforme o contrato atual do controller.
        final resposta = await _client.post(
          _uri('/api/mensagens/chamado/$chatId'),
          headers: _headersAutenticados(),
          body: jsonEncode({'conteudo': conteudo}),
        );
        _verificarSucesso(resposta, 'Enviar mensagem');
        final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
        return _mensagemDeMapa(dado);
      }, 'Enviar mensagem');

  // ---- Prioridade (ADMINISTRADOR) ----

  @override
  Future<Chamado> mudarPrioridade(int chamadoId, Prioridade prioridade) async =>
      _executar<Chamado>(() async {
        final resposta = await _client.patch(
          _uri('/api/chamados/$chamadoId/prioridade'),
          headers: _headersAutenticados(),
          body: jsonEncode({'prioridade': prioridade.apiName}),
        );
        _verificarSucesso(resposta, 'Mudar prioridade');
        final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
        return _chamadoDeMapa(dado);
      }, 'Mudar prioridade');

  // ---- Solicitação de técnico ----

  @override
  Future<SolicitacaoTecnico> solicitarAcessoTecnico() async =>
      _executar<SolicitacaoTecnico>(() async {
        final resposta = await _client.post(
          _uri('/api/solicitacao-tecnico'),
          headers: _headersAutenticados(),
        );
        _verificarSucesso(resposta, 'Solicitar acesso de técnico');
        final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
        return _solicitacaoDeMapa(dado);
      }, 'Solicitar acesso de técnico');

  @override
  Future<List<SolicitacaoTecnico>> listarSolicitacoesPendentes() async =>
      _executar<List<SolicitacaoTecnico>>(() async {
        final resposta = await _client.get(
          _uri('/api/solicitacao-tecnico/pendentes'),
          headers: _headersAutenticados(),
        );
        _verificarSucesso(resposta, 'Listar solicitações pendentes');
        final lista = _decodificarCorpo(resposta.body) as List<dynamic>;
        return lista.map((e) => _solicitacaoDeMapa(e as Map<String, dynamic>)).toList();
      }, 'Listar solicitações pendentes');

  @override
  Future<List<SolicitacaoTecnico>> listarTodasSolicitacoes() async =>
      _executar<List<SolicitacaoTecnico>>(() async {
        final resposta = await _client.get(
          _uri('/api/solicitacao-tecnico'),
          headers: _headersAutenticados(),
        );
        _verificarSucesso(resposta, 'Listar todas solicitações');
        final lista = _decodificarCorpo(resposta.body) as List<dynamic>;
        return lista.map((e) => _solicitacaoDeMapa(e as Map<String, dynamic>)).toList();
      }, 'Listar todas solicitações');

  @override
  Future<SolicitacaoTecnico> aprovarSolicitacao(int solicitacaoId) async =>
      _executar<SolicitacaoTecnico>(() async {
        final resposta = await _client.put(
          _uri('/api/solicitacao-tecnico/$solicitacaoId/aprovar'),
          headers: _headersAutenticados(),
        );
        _verificarSucesso(resposta, 'Aprovar solicitação');
        final dado = _decodificarCorpo(resposta.body) as Map<String, dynamic>;
        return _solicitacaoDeMapa(dado);
      }, 'Aprovar solicitação');

  // ---- Helpers de mapeamento ----

  Chamado _chamadoDeMapa(Map<String, dynamic> d) {
    return Chamado(
      id: d['id'] is int ? d['id'] : int.tryParse(d['id'].toString()) ?? 0,
      descricao: d['descricao'] ?? '',
      endereco: d['endereco'] ?? '',
      status: StatusChamado.fromApi(d['statusChamado'] ?? 'PENDENTE'),
      prioridade: Prioridade.fromApi(d['prioridade'] ?? 'BAIXA'),
      solicitante: Usuario(
        id: d['solicitanteId'] is int
            ? d['solicitanteId']
            : int.tryParse(d['solicitanteId'].toString()) ?? 0,
        nome: d['nomeSolicitante'] ?? '',
        perfil: Perfil.cliente,
      ),
      tecnico: d['tecnicoId'] != null
          ? Usuario(
              id: d['tecnicoId'] is int
                  ? d['tecnicoId']
                  : int.tryParse(d['tecnicoId'].toString()) ?? 0,
              nome: d['nomeTecnico'] ?? '',
              perfil: Perfil.tecnico,
            )
          : null,
      latitude: d['latitude'] is num ? d['latitude'].toDouble() : null,
      longitude: d['longitude'] is num ? d['longitude'].toDouble() : null,
      criadoEm: d['criadoEm'] != null ? DateTime.parse(d['criadoEm']) : null,
      concluidoEm: d['concluidoEm'] != null ? DateTime.parse(d['concluidoEm']) : null,
    );
  }

  HistoricoChamado _historicoDeMapa(Map<String, dynamic> d) {
    return HistoricoChamado(
      id: d['id'] is int ? d['id'] : int.tryParse(d['id'].toString()) ?? 0,
      chamadoId: d['chamadoId'] is int
          ? d['chamadoId']
          : int.tryParse(d['chamadoId'].toString()) ?? 0,
      usuarioNome: d['nomeUsuario'] ?? '',
      statusAnterior: StatusChamado.fromApi(d['statusAnterior'] ?? 'PENDENTE'),
      statusNovo: StatusChamado.fromApi(d['statusNovo'] ?? 'PENDENTE'),
      observacoes: d['observacoes'],
      criadoEm: d['criadoEm'] != null ? DateTime.parse(d['criadoEm']) : DateTime.now(),
    );
  }

  Chat _chatDeMapa(Map<String, dynamic> d) {
    return Chat(
      id: d['id'] is int ? d['id'] : int.tryParse(d['id'].toString()) ?? 0,
      chamadoId: d['chamadoId'] is int
          ? d['chamadoId']
          : int.tryParse(d['chamadoId'].toString()) ?? 0,
      tecnicoResponsavelId: d['tecnicoResponsavelId'] is int
          ? d['tecnicoResponsavelId']
          : int.tryParse(d['tecnicoResponsavelId'].toString()) ?? 0,
      nomeTecnicoResponsavel: d['nomeTecnicoResponsavel'] ?? '',
      criadoEm: d['dataCriacao'] != null ? DateTime.parse(d['dataCriacao']) : DateTime.now(),
    );
  }

  Mensagem _mensagemDeMapa(Map<String, dynamic> d) {
    return Mensagem(
      id: d['id'] is int ? d['id'] : int.tryParse(d['id'].toString()) ?? 0,
      remetenteNome: d['remetenteNome'] ?? '',
      destinatarioNome: d['destinatarioNome'] ?? '',
      conteudo: d['conteudo'] ?? '',
      criadoEm: d['criadoEm'] != null ? DateTime.parse(d['criadoEm']) : DateTime.now(),
    );
  }

  SolicitacaoTecnico _solicitacaoDeMapa(Map<String, dynamic> d) {
    return SolicitacaoTecnico(
      id: d['id'] is int ? d['id'] : int.tryParse(d['id'].toString()) ?? 0,
      usuarioId: d['usuarioId'] is int
          ? d['usuarioId']
          : int.tryParse(d['usuarioId'].toString()) ?? 0,
      nomeUsuario: d['nomeUsuario'] ?? '',
      status: StatusSolicitacao.fromApi(d['status'] ?? 'PENDENTE'),
      dataSolicitacao:
          d['dataSolicitacao'] != null ? DateTime.parse(d['dataSolicitacao']) : DateTime.now(),
      administradorResponsavelId: d['administradorResponsavelId'] is int
          ? d['administradorResponsavelId']
          : d['administradorResponsavelId'] != null
              ? int.tryParse(d['administradorResponsavelId'].toString())
              : null,
      nomeAdministradorResponsavel: d['nomeAdministradorResponsavel'],
    );
  }
}
