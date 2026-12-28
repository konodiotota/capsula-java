import 'package:material_ui/material_ui.dart';

import '../../app/dados.dart';
import '../../app/sessao.dart';
import '../../domain/models.dart';
import '../../shared/formatadores.dart';
import '../../shared/widgets/feedback.dart';
import '../../theme/capsula_theme.dart';

/// Painel do administrador para gerenciar solicitações de acesso de técnico.
///
/// Apenas usuários com perfil [Perfil.administrador] devem acessar esta tela.
/// O backend valida o papel em cada endpoint.
class SolicitacoesTecnicoPage extends StatefulWidget {
  const SolicitacoesTecnicoPage({super.key});

  @override
  State<SolicitacoesTecnicoPage> createState() =>
      _SolicitacoesTecnicoPageState();
}

class _SolicitacoesTecnicoPageState extends State<SolicitacoesTecnicoPage> {
  Carga<List<SolicitacaoTecnico>> _solicitacoes = const Carga(carregando: true);
  Object? _erro;

  Future<void> _carregar() async {
    setState(() {
      _solicitacoes = Carga(dados: _solicitacoes.dados, carregando: true);
      _erro = null;
    });
    try {
      final lista = await SessaoScope.of(context)
          .gateway
          .listarSolicitacoesPendentes();
      if (!mounted) return;
      setState(() => _solicitacoes = Carga(dados: lista));
    } catch (e) {
      if (mounted) setState(() => _erro = e);
    }
  }

  Future<void> _aprovar(SolicitacaoTecnico solicitacao) async {
    setState(() => _erro = null);
    try {
      await SessaoScope.of(context)
          .gateway
          .aprovarSolicitacao(solicitacao.id);
      if (!mounted) return;
      mostrarAviso(context, 'Solicitação de ${solicitacao.nomeUsuario} aprovada.');
      _carregar();
    } catch (e) {
      if (mounted) setState(() => _erro = e);
    }
  }

  bool _carregouInicial = false;

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    if (!_carregouInicial) {
      _carregouInicial = true;
      _carregar();
    }
  }

  @override
  Widget build(BuildContext context) {
    final usuario = SessaoScope.of(context).usuario!;
    final tema = Theme.of(context).textTheme;

    if (usuario.perfil != Perfil.administrador) {
      return EstadoVazio(
        icone: Icons.lock_outline,
        titulo: 'Acesso restrito',
        descricao:
            'Apenas administradores podem gerenciar solicitações de técnico.',
      );
    }

    return Align(
      alignment: Alignment.topLeft,
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 760),
        child: ListView(
          padding: const EdgeInsets.fromLTRB(20, 24, 20, 40),
          children: [
            Row(
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('Solicitações de técnico', style: tema.headlineMedium),
                      const SizedBox(height: 4),
                      Text(
                        'Avalie e aprove ou rejeite pedidos de clientes que '
                            'querem se tornar técnicos.',
                        style: tema.bodyMedium,
                      ),
                    ],
                  ),
                ),
                const SizedBox(width: 12),
                OutlinedButton.icon(
                  onPressed: _solicitacoes.carregando ? null : _carregar,
                  icon: const Icon(Icons.refresh),
                  label: const Text('Atualizar'),
                ),
              ],
            ),
            const SizedBox(height: 24),
            if (_erro != null) ...[
              Container(
                padding: const EdgeInsets.all(14),
                decoration: BoxDecoration(
                  color: Cores.alerta.withValues(alpha: .1),
                  border: Border(
                    left: BorderSide(color: Cores.alerta, width: 4),
                  ),
                ),
                child: Text(
                  mensagemDeErro(_erro!),
                  style: tema.bodyMedium?.copyWith(color: Cores.texto),
                ),
              ),
              const SizedBox(height: 16),
            ],
            if (_solicitacoes.dados == null) const Carregando() else ...[
              if (_solicitacoes.dados!.isEmpty)
                const EstadoVazio(
                  icone: Icons.task_alt_outlined,
                  titulo: 'Nenhuma solicitação pendente',
                  descricao:
                      'Quando um cliente solicitar acesso de técnico, ela aparecerá aqui.',
                )
              else ...[
                for (final s in _solicitacoes.dados!)
                  Container(
                    margin: const EdgeInsets.only(bottom: 12),
                    padding: const EdgeInsets.all(16),
                    decoration: BoxDecoration(
                      color: Cores.painel,
                      borderRadius: BorderRadius.circular(raioFolha),
                      border: Border.all(color: Cores.borda),
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    s.nomeUsuario,
                                    style: tema.titleMedium,
                                  ),
                                  const SizedBox(height: 4),
                                  Text(
                                    'Solicitado em ${dataHora(s.dataSolicitacao)}',
                                    style: Estilos.corpo(
                                        tamanho: 13, cor: Cores.apagado),
                                  ),
                                ],
                              ),
                            ),
                            Etiqueta(
                              s.status.label,
                              cor: Cores.prioridade(
                                s.status == StatusSolicitacao.aprovado
                                    ? Prioridade.baixa
                                    : s.status == StatusSolicitacao.rejeitado
                                        ? Prioridade.baixa
                                        : Prioridade.media,
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 16),
                        Row(
                          children: [
                            const Spacer(),
                            const SizedBox(width: 10),
                            FilledButton(
                              onPressed: () => _aprovar(s),
                              child: const Text('Aprovar'),
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
              ],
            ],
          ],
        ),
      ),
    );
  }
}
