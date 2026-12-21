import 'package:material_ui/material_ui.dart';

import '../domain/capsula_gateway.dart';
import '../domain/gateway_ficticio.dart';
import '../domain/models.dart';
import 'dados.dart';

/// Estado de autenticação e acesso ao [CapsulaGateway] para toda a árvore.
class Sessao extends ChangeNotifier {
  Sessao(this.gateway) : _gatewayOriginal = gateway;

  /// Gateway em uso. No modo demonstração ele é trocado pelo fictício.
  CapsulaGateway gateway;

  /// O gateway real do aplicativo, restaurado quando a demonstração termina.
  final CapsulaGateway _gatewayOriginal;
  Usuario? _usuario;
  Dados? _dados;

  Usuario? get usuario => _usuario;
  bool get autenticado => _usuario != null;

  /// True enquanto a sessão roda sobre o gateway fictício.
  bool get demonstracao => gateway is GatewayFicticio;

  /// Listas do usuário autenticado. Só existe depois do login.
  Dados get dados => _dados!;

  void _iniciar(Usuario usuario) {
    _usuario = usuario;
    _dados = Dados(gateway, usuario)..iniciar();
    notifyListeners();
  }

  Future<void> entrar(Credenciais credenciais) async =>
      _iniciar(await gateway.entrar(credenciais));

  /// Entra no modo demonstração com a [persona] escolhida. A interface passa
  /// a rodar sobre o [GatewayFicticio], sem tocar no servidor.
  Future<void> entrarDemonstracao(PersonaDemo persona) async {
    gateway = GatewayFicticio(persona);
    _iniciar(await gateway
        .entrar(const Credenciais(email: 'demo@capsula', senha: 'demo')));
  }

  /// Cria a conta e entra em seguida. O cadastro sempre cria um cliente.
  Future<void> cadastrar(NovoUsuario novo) async {
    await gateway.cadastrar(novo);
    await entrar(Credenciais(email: novo.email, senha: novo.senha));
  }

  Future<void> sair() async {
    await gateway.sair();
    // Na demo, sair da conta também encerra o modo demonstração.
    if (demonstracao) gateway = _gatewayOriginal;
    _dados?.encerrar();
    _dados = null;
    _usuario = null;
    notifyListeners();
  }
}

class SessaoScope extends InheritedNotifier<Sessao> {
  const SessaoScope({super.key, required Sessao sessao, required super.child})
      : super(notifier: sessao);

  static Sessao of(BuildContext context) {
    final scope = context.dependOnInheritedWidgetOfExactType<SessaoScope>();
    assert(scope != null, 'SessaoScope ausente na árvore de widgets');
    return scope!.notifier!;
  }
}
