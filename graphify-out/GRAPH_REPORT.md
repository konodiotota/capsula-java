# Graph Report - capsula  (2026-12-15)

## Corpus Check
- Corpus is ~33,356 words - fits in a single context window. You may not need a graph.

## Summary
- 1146 nodes · 1923 edges · 76 communities (50 shown, 26 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 136 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- capsula_theme.dart
- models.dart
- chamados_page.dart
- AppDelegate
- gateway_de_teste.dart
- SolicitacaoTecnico
- Usuario
- Chat
- _
- my_application.cc
- HistoricoChamado
- chamado_detalhe.dart
- Chamado
- fundo_animado.dart
- app_shell.dart
- auth_page.dart
- security_scan.py
- dados.dart
- pubspec.yaml
- capsula_gateway.dart
- feedback.dart
- regras.dart
- painel.dart
- conversa_view.dart
- map_integration_slot.dart
- chats_page.dart
- lombok.Getter
- StatelessWidget
- package:material_ui/material_ui.dart
- StatusChamadoEnum
- sessao.dart
- novo_chamado_page.dart
- win32_window.cpp
- utils.cpp
- State
- .Create()
- ChatService
- UsuarioRepositoryTest.java
- formatadores.dart
- Win32Window
- main.dart
- Capsula - frontend Flutter
- .MessageHandler()
- manifest.json
- PrioridadeEnum
- conta_page.dart
- FlutterWindow
- .MessageHandler()
- Capsula - Sistema de Chamados Técnicos
- marca.dart
- HistoricoChamadoResponseDTO
- CustomPainter
- analysis_options.yaml
- UsuarioCadastroRequestDTO
- Securityconfig.java
- FlutterWindow::OnCreate()
- MensagemResponseDTO
- Sessao
- CapsulaApplication.java
- CapsulaGateway
- fontes_de_teste.dart
- ChamadoRequestDTO
- FalhaApi
- FlutterActivity
- com.alves:capsula

## God Nodes (most connected - your core abstractions)
1. `Usuario` - 69 edges
2. `Chamado` - 46 edges
3. `_` - 45 edges
4. `HistoricoChamado` - 31 edges
5. `Win32Window` - 27 edges
6. `Chat` - 27 edges
7. `StatusChamadoEnum` - 23 edges
8. `SolicitacaoTecnico` - 21 edges
9. `Mensagem` - 19 edges
10. `ChamadoRepository` - 19 edges

## Surprising Connections (you probably didn't know these)
- `Trajeto do chamado (cinco estações, PENDENTE a FINALIZADO)` --shares_data_with--> `HistoricoChamadoResponseDTO`  [EXTRACTED]
  frontend/README.md → src/main/java/com/alves/capsula/model/dto/HistoricoChamadoResponseDTO.java
- `Backend ainda sem API (lacunas)` --references--> `AutenticacaoController`  [EXTRACTED]
  frontend/README.md → src/main/java/com/alves/capsula/controller/AutenticacaoController.java
- `Backend ainda sem API (lacunas)` --references--> `UsuarioController`  [EXTRACTED]
  frontend/README.md → src/main/java/com/alves/capsula/controller/UsuarioController.java
- `Capsula - Sistema de Chamados Técnicos` --references--> `Chamado`  [EXTRACTED]
  readme.md → src/main/java/com/alves/capsula/entity/Chamado.java
- `Capsula - Sistema de Chamados Técnicos` --references--> `HistoricoChamado`  [EXTRACTED]
  readme.md → src/main/java/com/alves/capsula/entity/HistoricoChamado.java

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Stack do backend Capsula** — readme_spring_boot, readme_spring_data_jpa, readme_postgresql, readme_maven [EXTRACTED 1.00]
- **Integração frontend-backend via CapsulaGateway** — frontend_readme_gateway_abstraction, frontend_readme_backend_sem_api, frontend_lib_domain_capsula_gateway_capsulagateway, frontend_lib_domain_capsula_gateway_semapicapsulagateway [EXTRACTED 1.00]

## Communities (76 total, 26 thin omitted)

### Community 0 - "capsula_theme.dart"
Cohesion: 0.04
Nodes (41): alerta, amarelo, apagado, base, borda, bordaForte, botao, brasa (+33 more)

### Community 1 - "models.dart"
Cohesion: 0.05
Nodes (40): apiName, atende, Chamado, chamadoId, Chat, concluidoEm, conteudo, Credenciais (+32 more)

### Community 2 - "chamados_page.dart"
Cohesion: 0.05
Nodes (35): aceita, aoAbrir, aoAtualizar, aoEscolher, aoLimpar, aoMudarBusca, aoMudarVisao, aoNovo (+27 more)

### Community 3 - "AppDelegate"
Cohesion: 0.06
Nodes (13): Cocoa, Flutter, FlutterMacOS, Foundation, AppDelegate, SceneDelegate, RunnerTests, RegisterGeneratedPlugins() (+5 more)

### Community 4 - "gateway_de_teste.dart"
Cohesion: 0.06
Nodes (26): abrirChat, aceitarChamado, cadastrar, cancelarChamado, chamadas, _chamados, chamadosDisponiveis, criarChamado (+18 more)

### Community 5 - "SolicitacaoTecnico"
Cohesion: 0.10
Nodes (8): StatusSolicitacaoEnum, APROVADO, PENDENTE, REJEITADO, SolicitacaoTecnico, SolicitacaoTecnicoResponseDTO, SolicitacaoTecnicoRepository, SolicitacaoTecnicoService

### Community 6 - "Usuario"
Cohesion: 0.12
Nodes (7): PerfilEnum, ADMINISTRADOR, CLIENTE, TECNICO, Usuario, UsuarioRepository, UsuarioService

### Community 7 - "Chat"
Cohesion: 0.12
Nodes (5): Chat, Mensagem, ChatRepository, MensagemRepository, MensagemService

### Community 8 - "_"
Cohesion: 0.07
Nodes (27): StatusChamado, _, alcancada, animar, atual, build, chamado, cor (+19 more)

### Community 9 - "my_application.cc"
Cohesion: 0.09
Nodes (14): fl_register_plugins(), main(), first_frame_cb(), my_application_activate(), my_application_class_init(), my_application_dispose(), my_application_init(), my_application_local_command_line() (+6 more)

### Community 10 - "HistoricoChamado"
Cohesion: 0.12
Nodes (3): HistoricoChamado, HistoricoChamadoRepository, HistoricoChamadoService

### Community 11 - "chamado_detalhe.dart"
Cohesion: 0.08
Nodes (21): _abrirConversa, aoFechar, _avancou, build, _Campo, _carregarHistorico, chamado, _confirmarCancelamento (+13 more)

### Community 13 - "fundo_animado.dart"
Cohesion: 0.09
Nodes (16): balanco, build, child, createState, didChangeDependencies, dispose, _Forma, FundoAnimado (+8 more)

### Community 14 - "app_shell.dart"
Cohesion: 0.08
Nodes (18): aoMudar, aoTocar, ativo, atual, build, _chatInicial, contador, createState (+10 more)

### Community 15 - "auth_page.dart"
Cohesion: 0.08
Nodes (20): _alternar, aoAlternar, aoEnviar, aoVerSenha, _Apresentacao, build, _cadastro, createState (+12 more)

### Community 16 - "security_scan.py"
Cohesion: 0.17
Nodes (6): main(), run_full_scan(), scan_code_patterns(), scan_configuration(), scan_dependencies(), scan_secrets()

### Community 17 - "dados.dart"
Cohesion: 0.09
Nodes (20): atualizar, build, Carga, carregando, carregarChats, carregarDisponiveis, carregarMeus, chats (+12 more)

### Community 18 - "pubspec.yaml"
Cohesion: 0.09
Nodes (21): dependencies, cupertino_icons, flutter, material_ui, description, dev_dependencies, flutter_lints, flutter_test (+13 more)

### Community 19 - "capsula_gateway.dart"
Cohesion: 0.10
Nodes (19): abrirChat, aceitarChamado, cadastrar, cancelarChamado, chamadosDisponiveis, criarChamado, entrar, enviarMensagem (+11 more)

### Community 20 - "feedback.dart"
Cohesion: 0.10
Nodes (19): Prioridade, acao, aoTentar, build, Carregando, cor, descricao, erro (+11 more)

### Community 21 - "regras.dart"
Cohesion: 0.10
Nodes (18): AcaoChamado, avancar, cancelar, concluida, conversar, descricao, _email, endereco (+10 more)

### Community 22 - "painel.dart"
Cohesion: 0.10
Nodes (17): animar, aoTocar, build, child, cor, espessura, Janela, padding (+9 more)

### Community 23 - "conversa_view.dart"
Cohesion: 0.10
Nodes (16): _atualizador, _Balao, build, _carregar, chat, createState, didChangeDependencies, dispose (+8 more)

### Community 24 - "map_integration_slot.dart"
Cohesion: 0.10
Nodes (14): build, endereco, latitude, longitude, MapaChamado, mapBuilder, numero, paint (+6 more)

### Community 25 - "chats_page.dart"
Cohesion: 0.12
Nodes (12): _abrir, build, chat, chatInicial, ChatsPage, _ChatsPageState, ConversaPage, createState (+4 more)

### Community 27 - "StatelessWidget"
Cohesion: 0.12
Nodes (16): _Formulario, _Ilustracao, _Pessoas, _Barra, _Cabecalho, _Cartao, _Corpo, _Icone (+8 more)

### Community 28 - "package:material_ui/material_ui.dart"
Cohesion: 0.13
Nodes (8): BotaoTema, build, rotulo, alternar, escuro, of, TemaScope, updateShouldNotify

### Community 29 - "StatusChamadoEnum"
Cohesion: 0.17
Nodes (8): StatusChamadoEnum, ACAMINHO, ACEITO, ATENDIMENTO, CANCELADO, FINALIZADO, PENDENTE, ChamadoRepository

### Community 30 - "sessao.dart"
Cohesion: 0.14
Nodes (9): autenticado, cadastrar, _dados, entrar, gateway, _iniciar, of, sair (+1 more)

### Community 31 - "novo_chamado_page.dart"
Cohesion: 0.15
Nodes (10): build, createState, _descricao, dispose, _endereco, _enviando, _enviar, _form (+2 more)

### Community 32 - "win32_window.cpp"
Cohesion: 0.16
Nodes (5): Win32Window::Show(), EnableNonClientDpiScaling, WindowClassRegistrar, class_registered_, instance_

### Community 33 - "utils.cpp"
Cohesion: 0.18
Nodes (4): wWinMain(), CreateAndAttachConsole(), GetCommandLineArguments(), Utf8FromUtf16()

### Community 34 - "State"
Cohesion: 0.20
Nodes (12): AuthPage, _AuthPageState, ChamadoDetalhe, _ChamadoDetalheState, ChamadosPage, _ChamadosPageState, ConversaView, _ConversaViewState (+4 more)

### Community 35 - ".Create()"
Cohesion: 0.14
Nodes (8): Scale(), Point, x, y, Size, height, width, Win32Window::Win32Window()

### Community 37 - "UsuarioRepositoryTest.java"
Cohesion: 0.26
Nodes (3): CapsulaApplicationTests, UsuarioRepositoryTest, UsuarioServiceTest

### Community 38 - "formatadores.dart"
Cohesion: 0.15
Nodes (12): ano, d, dataHora, diff, _dois, hora, iniciais, _meses (+4 more)

### Community 39 - "Win32Window"
Cohesion: 0.17
Nodes (6): Win32Window::Destroy(), Win32Window::GetClientArea(), Win32Window, child_content_, quit_on_close_, window_handle_

### Community 40 - "main.dart"
Cohesion: 0.17
Nodes (8): _alternarTema, build, createState, dispose, _escuro, gateway, main, _sessao

### Community 41 - "Capsula - frontend Flutter"
Cohesion: 0.17
Nodes (5): Capsula - frontend Flutter, flutter_bootstrap.js (loader do Flutter web), Página de entrada web do Flutter (index.html), manifest.json (manifesto web), ChatResponseDTO

### Community 44 - "manifest.json"
Cohesion: 0.18
Nodes (10): background_color, description, display, icons, name, orientation, prefer_related_applications, short_name (+2 more)

### Community 45 - "PrioridadeEnum"
Cohesion: 0.22
Nodes (5): PrioridadeEnum, ALTA, BAIXA, MEDIA, URGENTE

### Community 46 - "conta_page.dart"
Cohesion: 0.22
Nodes (6): build, ContaPage, _ContaPageState, createState, _saindo, _sair

### Community 48 - "FlutterWindow"
Cohesion: 0.20
Nodes (5): FlutterWindow::OnDestroy(), FlutterWindow, flutter_controller_, project_, Win32Window::OnDestroy()

### Community 51 - "Capsula - Sistema de Chamados Técnicos"
Cohesion: 0.25
Nodes (6): Capsula - Sistema de Chamados Técnicos, Configuração do banco por variáveis de ambiente (DB_URL, DB_USERNAME, DB_PASSWORD), Maven / Maven Wrapper, PostgreSQL, Spring Boot, Spring Data JPA / Hibernate

### Community 52 - "marca.dart"
Cohesion: 0.25
Nodes (6): build, _grade, Marca, paint, shouldRepaint, tamanho

### Community 54 - "CustomPainter"
Cohesion: 0.29
Nodes (6): _IlustracaoPainter, _Planta, _FundoPainter, _CapsulaPainter, _PicotePainter, _QuadroPainter

### Community 55 - "analysis_options.yaml"
Cohesion: 0.29
Nodes (6): analyzer, exclude, include, linter, rules, prefer_single_quotes

### Community 58 - "FlutterWindow::OnCreate()"
Cohesion: 0.40
Nodes (3): RegisterPlugins(), FlutterWindow::OnCreate(), Win32Window::OnCreate()

### Community 60 - "Sessao"
Cohesion: 0.40
Nodes (3): Dados, Sessao, SessaoScope

### Community 62 - "CapsulaGateway"
Cohesion: 0.67
Nodes (3): CapsulaGateway, SemApiCapsulaGateway, GatewayDeTeste

## Knowledge Gaps
- **435 isolated node(s):** `erro`, `carregando`, `gateway`, `usuario`, `_encerrado` (+430 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 652 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **26 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Backend ainda sem API (lacunas)` connect `map_integration_slot.dart` to `Chat`, `Capsula - frontend Flutter`, `HistoricoChamado`, `MensagemResponseDTO`, `CapsulaGateway`?**
  _High betweenness centrality (0.231) - this node is a cross-community bridge._
- **What connects `erro`, `carregando`, `gateway` to the rest of the system?**
  _435 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `capsula_theme.dart` be split into smaller, more focused modules?**
  _Cohesion score 0.044444444444444446 - nodes in this community are weakly interconnected._
- **Why does `MapaChamado` connect `map_integration_slot.dart` to `StatelessWidget`?**
  _High betweenness centrality (0.183) - this node is a cross-community bridge._
- **Should `models.dart` be split into smaller, more focused modules?**
  _Cohesion score 0.04878048780487805 - nodes in this community are weakly interconnected._
- **Why does `_` connect `_` to `flutter_window.h`, `security_scan.py`, `conversa_view.dart`, `marca.dart`, `painel.dart`, `CustomPainter`, `chats_page.dart`, `StatelessWidget`, `package:material_ui/material_ui.dart`?**
  _High betweenness centrality (0.132) - this node is a cross-community bridge._
- **Should `chamados_page.dart` be split into smaller, more focused modules?**
  _Cohesion score 0.05263157894736842 - nodes in this community are weakly interconnected._