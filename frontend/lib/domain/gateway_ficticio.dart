import 'dart:async';
import 'dart:math';

import 'capsula_gateway.dart';
import 'models.dart';

/// Perfil com que o visitante entra no modo demonstração. Define o usuário
/// logado e, com ele, o que a interface mostra: o cliente abre e acompanha
/// chamados; o técnico vê a fila de disponíveis e conduz o atendimento.
enum PersonaDemo { cliente, tecnico }

/// Gateway com dados fictícios em memória, para mostrar a interface sem o
/// backend. Todas as operações funcionam: criar, aceitar, avançar o trajeto,
/// cancelar e conversar — e cada mudança de status registra histórico, como o
/// `ChamadoService` faria. Os dados morrem com a instância: sair da sessão
/// recomeça a demonstração do zero.
class GatewayFicticio implements CapsulaGateway {
  GatewayFicticio(this.persona) {
    _semear();
  }

  final PersonaDemo persona;
  final _sorteio = Random();

  late Usuario _eu;
  late List<Usuario> _usuarios;
  late List<Chamado> _chamados;
  late List<HistoricoChamado> _historicos;
  late List<Chat> _chats;
  final _mensagens = <int, List<Mensagem>>{};
  final _respostaSeguinte = <int, int>{};
  int _proximoChamado = 0;
  int _proximoChat = 0;
  int _proximaMensagem = 0;
  int _proximoHistorico = 0;

  /// Latência simulada para que os estados de carregamento apareçam.
  Future<void> _esperar([int ms = 380]) =>
      Future<void>.delayed(Duration(milliseconds: ms + _sorteio.nextInt(180)));

  void _semear() {
    final agora = DateTime.now();
    DateTime atras({int dias = 0, int horas = 0, int minutos = 0}) =>
        agora.subtract(Duration(days: dias, hours: horas, minutes: minutos));
    DateTime depoisDe(DateTime d, {int horas = 0, int minutos = 0}) =>
        d.add(Duration(hours: horas, minutes: minutos));

    _usuarios = const [
      Usuario(
        id: 1,
        nome: 'Carlos Meirelles',
        email: 'carlos.meirelles@exemplo.com',
        perfil: Perfil.tecnico,
      ),
      Usuario(
        id: 2,
        nome: 'Ana Ribeiro',
        email: 'ana.ribeiro@exemplo.com',
        perfil: Perfil.cliente,
      ),
      Usuario(
        id: 3,
        nome: 'Beatriz Nunes',
        email: 'beatriz.nunes@exemplo.com',
        perfil: Perfil.cliente,
      ),
      Usuario(
        id: 4,
        nome: 'Otávio Lima',
        email: 'otavio.lima@exemplo.com',
        perfil: Perfil.cliente,
      ),
    ];
    final ana = _usuarios[1];
    final carlos = _usuarios[0];
    final beatriz = _usuarios[2];
    final otavio = _usuarios[3];
    _eu = switch (persona) {
      PersonaDemo.cliente => ana,
      PersonaDemo.tecnico => carlos,
    };

    final abertura1 = atras(dias: 4, horas: 5, minutos: 20);
    final abertura2 = atras(horas: 5, minutos: 5);
    final abertura4 = atras(dias: 6, horas: 3);
    final abertura5 = atras(horas: 2, minutos: 10);
    final abertura6 = atras(horas: 1, minutos: 5);

    _chamados = [
      Chamado(
        id: 1,
        descricao:
            'Impressora da recepção não liga; o painel fica todo apagado.',
        endereco: 'Rua das Acácias, 240 — Recepção, Centro',
        status: StatusChamado.finalizado,
        prioridade: Prioridade.media,
        solicitante: ana,
        tecnico: carlos,
        criadoEm: abertura1,
        concluidoEm: depoisDe(abertura1, horas: 4),
      ),
      Chamado(
        id: 2,
        descricao:
            'Ar-condicionado da sala 204 não refrigera e goteja sobre a mesa.',
        endereco: 'Av. das Araucárias, 1155 — Sala 204',
        status: StatusChamado.atendimento,
        prioridade: Prioridade.alta,
        solicitante: ana,
        tecnico: carlos,
        latitude: -25.42840,
        longitude: -49.27330,
        criadoEm: abertura2,
      ),
      Chamado(
        id: 3,
        descricao: 'Lâmpadas queimadas na garagem coberta, vagas 12 a 18.',
        endereco: 'Av. das Araucárias, 1155 — Garagem G2',
        status: StatusChamado.pendente,
        prioridade: Prioridade.baixa,
        solicitante: ana,
        criadoEm: atras(dias: 1, horas: 2),
      ),
      Chamado(
        id: 4,
        descricao: 'Cadeira da recepção com o mecanismo de inclinação travado.',
        endereco: 'Rua das Acácias, 240 — Recepção',
        status: StatusChamado.cancelado,
        prioridade: Prioridade.media,
        solicitante: ana,
        criadoEm: abertura4,
        concluidoEm: atras(dias: 6, horas: 0, minutos: 10),
      ),
      Chamado(
        id: 5,
        descricao: 'Vazamento na pia da copa alagando o corredor do estoque.',
        endereco: 'Rua dos Pinheiros, 87 — Copa, Térreo',
        status: StatusChamado.aCaminho,
        prioridade: Prioridade.urgente,
        solicitante: beatriz,
        tecnico: carlos,
        latitude: -25.44110,
        longitude: -49.27600,
        criadoEm: abertura5,
      ),
      Chamado(
        id: 6,
        descricao: 'Porta eletrônica da garagem para no meio do trilho.',
        endereco: 'Rua dos Pinheiros, 87 — Garagem',
        status: StatusChamado.aceito,
        prioridade: Prioridade.media,
        solicitante: otavio,
        tecnico: carlos,
        criadoEm: abertura6,
      ),
      Chamado(
        id: 7,
        descricao: 'Interfone do bloco B sem áudio nos dois sentidos.',
        endereco: 'Rua dos Pinheiros, 87 — Bloco B',
        status: StatusChamado.pendente,
        prioridade: Prioridade.alta,
        solicitante: beatriz,
        criadoEm: atras(minutos: 40),
      ),
      Chamado(
        id: 8,
        descricao: 'Notebook da frente de caixa desligando sozinho.',
        endereco: 'Av. das Araucárias, 1155 — Caixa 2',
        status: StatusChamado.pendente,
        prioridade: Prioridade.media,
        solicitante: otavio,
        criadoEm: atras(minutos: 15),
      ),
    ];

    var hid = 0;
    HistoricoChamado h(
      int chamadoId,
      Usuario quem,
      StatusChamado de,
      StatusChamado para,
      DateTime quando, [
      String? observacoes,
    ]) =>
        HistoricoChamado(
          id: ++hid,
          chamadoId: chamadoId,
          usuarioNome: quem.nome,
          statusAnterior: de,
          statusNovo: para,
          criadoEm: quando,
          observacoes: observacoes,
        );

    _historicos = [
      h(1, carlos, StatusChamado.pendente, StatusChamado.aceito,
          depoisDe(abertura1, minutos: 35)),
      h(1, carlos, StatusChamado.aceito, StatusChamado.aCaminho,
          depoisDe(abertura1, horas: 2)),
      h(1, carlos, StatusChamado.aCaminho, StatusChamado.atendimento,
          depoisDe(abertura1, horas: 2, minutos: 45)),
      h(
        1,
        carlos,
        StatusChamado.atendimento,
        StatusChamado.finalizado,
        depoisDe(abertura1, horas: 4),
        'Impressora substituída por uma unidade de reserva; testada com uma '
            'página de cada gaveta.',
      ),
      h(
        4,
        ana,
        StatusChamado.pendente,
        StatusChamado.cancelado,
        atras(dias: 6, horas: 0, minutos: 10),
        'Resolvido internamente pela equipe de manutenção.',
      ),
      h(
        2,
        carlos,
        StatusChamado.pendente,
        StatusChamado.aceito,
        depoisDe(abertura2, minutos: 40),
        'Levando manômetro e bomba de teste.',
      ),
      h(2, carlos, StatusChamado.aceito, StatusChamado.aCaminho,
          depoisDe(abertura2, minutos: 70)),
      h(
        2,
        carlos,
        StatusChamado.aCaminho,
        StatusChamado.atendimento,
        depoisDe(abertura2, minutos: 95),
        'Falha na placa da evaporadora; peça encomendada com o fornecedor.',
      ),
      h(5, carlos, StatusChamado.pendente, StatusChamado.aceito,
          depoisDe(abertura5, minutos: 15)),
      h(5, carlos, StatusChamado.aceito, StatusChamado.aCaminho,
          depoisDe(abertura5, minutos: 35)),
      h(6, carlos, StatusChamado.pendente, StatusChamado.aceito,
          depoisDe(abertura6, minutos: 20)),
    ];
    _proximoHistorico = _historicos.length + 1;

    _chats = [
      Chat(
        id: 1,
        chamadoId: 2,
        tecnicoResponsavelId: carlos.id,
        nomeTecnicoResponsavel: carlos.nome,
        criadoEm: depoisDe(abertura2, minutos: 40),
      ),
      Chat(
        id: 2,
        chamadoId: 5,
        tecnicoResponsavelId: carlos.id,
        nomeTecnicoResponsavel: carlos.nome,
        criadoEm: depoisDe(abertura5, minutos: 15),
      ),
      Chat(
        id: 3,
        chamadoId: 1,
        tecnicoResponsavelId: carlos.id,
        nomeTecnicoResponsavel: carlos.nome,
        criadoEm: depoisDe(abertura1, minutos: 35),
      ),
    ];
    _proximoChat = 4;

    var mid = 100;
    Mensagem m(String de, String para, String texto, DateTime quando) =>
        Mensagem(
          id: mid++,
          remetenteNome: de,
          destinatarioNome: para,
          conteudo: texto,
          criadoEm: quando,
        );

    _mensagens
      ..clear()
      ..addAll({
        1: [
          m(ana.nome, carlos.nome,
              'Oi, Carlos! A sala 204 é no segundo andar; a portaria já sabe '
                  'da sua visita.',
              atras(horas: 4, minutos: 10)),
          m(carlos.nome, ana.nome,
              'Obrigado, Ana. Trouxe o manômetro; chego em uns vinte minutos.',
              atras(horas: 3, minutos: 50)),
          m(ana.nome, carlos.nome,
              'Perfeito. A sala de máquinas está destrancada.',
              atras(horas: 3, minutos: 5)),
        ],
        2: [
          m(beatriz.nome, carlos.nome,
              'A água já alcançou o corredor do estoque. Consegue vir rápido?',
              atras(horas: 1, minutos: 50)),
          m(carlos.nome, beatriz.nome,
              'Estou a caminho. Avisei a limpeza para deixar o piso de '
                  'borracha pronto.',
              atras(horas: 1, minutos: 35)),
        ],
        3: [
          m(carlos.nome, ana.nome,
              'Impressora substituída e testada. Deixei o manual da nova na '
                  'gaveta da recepção.',
              atras(dias: 4, horas: 1)),
        ],
      });
    _proximaMensagem = mid;
    _proximoChamado = 9;
    _respostaSeguinte.clear();
  }

  @override
  Future<Usuario> entrar(Credenciais credenciais) async {
    await _esperar(520);
    return _eu;
  }

  @override
  Future<Usuario> cadastrar(NovoUsuario usuario) async {
    await _esperar(520);
    return _eu;
  }

  /// Recomeça a demonstração do zero na próxima entrada.
  @override
  Future<void> sair() async => _semear();

  @override
  Future<List<Chamado>> meusChamados() async {
    await _esperar();
    return [
      for (final c in _chamados)
        if (c.solicitante.id == _eu.id || c.tecnico?.id == _eu.id) c,
    ];
  }

  @override
  Future<List<Chamado>> chamadosDisponiveis() async {
    await _esperar();
    return [
      for (final c in _chamados)
        if (c.status == StatusChamado.pendente) c,
    ];
  }

  @override
  Future<Chamado> criarChamado(NovoChamado novo) async {
    await _esperar();
    final c = Chamado(
      id: _proximoChamado++,
      descricao: novo.descricao,
      endereco: novo.endereco,
      status: StatusChamado.pendente,
      prioridade: Prioridade.media,
      solicitante: _eu,
      criadoEm: DateTime.now(),
    );
    _chamados.add(c);
    return c;
  }

  @override
  Future<Chamado> aceitarChamado(int chamadoId) => _avancar(
        chamadoId,
        StatusChamado.aceito,
        observacoes: 'Chamado aceito para atendimento.',
      );

  @override
  Future<Chamado> iniciarDeslocamento(int chamadoId) =>
      _avancar(chamadoId, StatusChamado.aCaminho);

  @override
  Future<Chamado> iniciarAtendimento(int chamadoId) =>
      _avancar(chamadoId, StatusChamado.atendimento);

  @override
  Future<Chamado> finalizarAtendimento(int chamadoId) => _avancar(
        chamadoId,
        StatusChamado.finalizado,
        observacoes: 'Serviço concluído e testado no local.',
      );

  @override
  Future<Chamado> cancelarChamado(int chamadoId) =>
      _avancar(chamadoId, StatusChamado.cancelado);

  @override
  Future<List<HistoricoChamado>> historico(int chamadoId) async {
    await _esperar(220);
    return [for (final h in _historicos) if (h.chamadoId == chamadoId) h];
  }

  @override
  Future<List<Chat>> meusChats() async {
    await _esperar(300);
    return [for (final chat in _chats) if (_participo(chat)) chat];
  }

  @override
  Future<Chat> abrirChat(int chamadoId) async {
    await _esperar();
    final c = _chamadoPorId(chamadoId);
    if (c == null) throw FalhaApi('O chamado $chamadoId não existe.');
    for (final chat in _chats) {
      if (chat.chamadoId == chamadoId) return chat;
    }
    final tecnico = c.tecnico;
    if (tecnico == null) {
      throw const FalhaApi(
          'A conversa abre quando um técnico aceita o chamado.');
    }
    final chat = Chat(
      id: _proximoChat++,
      chamadoId: chamadoId,
      tecnicoResponsavelId: tecnico.id,
      nomeTecnicoResponsavel: tecnico.nome,
      criadoEm: DateTime.now(),
    );
    _chats.add(chat);
    _mensagens[chat.id] = [];
    return chat;
  }

  @override
  Future<List<Mensagem>> mensagens(int chatId) async {
    await _esperar(240);
    return List.of(_mensagens[chatId] ?? const []);
  }

  @override
  Future<Mensagem> enviarMensagem(int chatId, String conteudo) async {
    await _esperar(200);
    Chat? destino;
    for (final chat in _chats) {
      if (chat.id == chatId) destino = chat;
    }
    if (destino == null) throw FalhaApi('A conversa $chatId não existe.');
    final mensagem = Mensagem(
      id: _proximaMensagem++,
      remetenteNome: _eu.nome,
      destinatarioNome: _outroLado(destino),
      conteudo: conteudo,
      criadoEm: DateTime.now(),
    );
    (_mensagens[chatId] ??= []).add(mensagem);
    _responderDepois(destino);
    return mensagem;
  }

  Chamado? _chamadoPorId(int id) {
    for (final c in _chamados) {
      if (c.id == id) return c;
    }
    return null;
  }

  bool _participo(Chat chat) =>
      chat.tecnicoResponsavelId == _eu.id ||
      _chamadoPorId(chat.chamadoId)?.solicitante.id == _eu.id;

  /// Nome do participante do outro lado da conversa.
  String _outroLado(Chat chat) {
    final c = _chamadoPorId(chat.chamadoId);
    if (chat.tecnicoResponsavelId == _eu.id) {
      return c?.solicitante.nome ?? chat.nomeTecnicoResponsavel;
    }
    return chat.nomeTecnicoResponsavel;
  }

  /// Registra a mudança de status, com histórico e conclução, como o backend.
  Future<Chamado> _avancar(
    int chamadoId,
    StatusChamado novo, {
    String? observacoes,
  }) async {
    await _esperar();
    final i = _chamados.indexWhere((c) => c.id == chamadoId);
    if (i == -1) throw FalhaApi('O chamado $chamadoId não existe.');
    final atual = _chamados[i];
    if (atual.status.encerrado) {
      throw FalhaApi(
          'O chamado ${atual.id} já está ${atual.status.label.toLowerCase()}.');
    }
    var tecnico = atual.tecnico;
    if (novo == StatusChamado.aceito) tecnico ??= _eu;
    _historicos.add(HistoricoChamado(
      id: _proximoHistorico++,
      chamadoId: chamadoId,
      usuarioNome: _eu.nome,
      statusAnterior: atual.status,
      statusNovo: novo,
      observacoes: observacoes,
      criadoEm: DateTime.now(),
    ));
    final avancado = Chamado(
      id: atual.id,
      descricao: atual.descricao,
      endereco: atual.endereco,
      status: novo,
      prioridade: atual.prioridade,
      solicitante: atual.solicitante,
      tecnico: tecnico,
      latitude: atual.latitude,
      longitude: atual.longitude,
      criadoEm: atual.criadoEm,
      concluidoEm: novo.encerrado ? DateTime.now() : atual.concluidoEm,
    );
    _chamados[i] = avancado;
    return avancado;
  }

  /// Respostas prontas do técnico, para a conversa ficar viva na demo.
  static const _respostasDoTecnico = [
    'Recebido! Vou verificar por aqui.',
    'Perfeito, obrigado pelo aviso.',
    'Anotado. Qualquer novidade eu mando mensagem por aqui.',
    'Certo! Se precisar de mais alguma coisa, é só falar.',
  ];

  /// Respostas prontas do cliente.
  static const _respostasDoCliente = [
    'Boa, obrigado por avisar!',
    'Entendi. Assim que resolver por aqui eu te aviso.',
    'Perfeito, pode deixar.',
    'Anotado! Qualquer coisa eu chamo de novo.',
  ];

  /// O outro lado responde depois de um instante. A conversa recarrega a
  /// lista a cada 10 segundos, quando a resposta aparece.
  void _responderDepois(Chat chat) {
    Timer(const Duration(milliseconds: 1600), () {
      final frases =
          _eu.perfil.atende ? _respostasDoCliente : _respostasDoTecnico;
      final indice = _respostaSeguinte[chat.id] ?? 0;
      _respostaSeguinte[chat.id] = indice + 1;
      (_mensagens[chat.id] ??= []).add(Mensagem(
        id: _proximaMensagem++,
        remetenteNome: _outroLado(chat),
        destinatarioNome: _eu.nome,
        conteudo: frases[indice % frases.length],
        criadoEm: DateTime.now(),
      ));
    });
  }
}
