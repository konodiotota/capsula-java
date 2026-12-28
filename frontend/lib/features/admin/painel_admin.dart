import 'package:material_ui/material_ui.dart';

import '../../app/dados.dart';
import '../../app/sessao.dart';
import '../../domain/models.dart';
import '../../shared/widgets/feedback.dart';
import '../../shared/widgets/rota_chamado.dart';
import '../../theme/capsula_theme.dart';

/// Painel do administrador: visualização de chamados e alteração de prioridade.
///
/// Apenas usuários com perfil [Perfil.administrador] devem acessar esta tela.
/// O backend valida o papel em cada endpoint.
class PainelAdminPage extends StatefulWidget {
  const PainelAdminPage({super.key});

  @override
  State<PainelAdminPage> createState() => _PainelAdminPageState();
}

class _PainelAdminPageState extends State<PainelAdminPage> {
  Carga<List<Chamado>> _chamados = const Carga(carregando: true);
  Object? _erro;

  Future<void> _carregar() async {
    setState(() {
      _chamados = Carga(dados: _chamados.dados, carregando: true);
      _erro = null;
    });
    try {
      final lista = await SessaoScope.of(context).gateway.chamadosDisponiveis();
      if (!mounted) return;
      setState(() => _chamados = Carga(dados: lista));
    } catch (e) {
      if (mounted) setState(() => _erro = e);
    }
  }

  Future<void> _mudarPrioridade(Chamado chamado, Prioridade nova) async {
    setState(() => _erro = null);
    try {
      final atualizado = await SessaoScope.of(context)
          .gateway
          .mudarPrioridade(chamado.id, nova);
      if (!mounted) return;
      SessaoScope.of(context).dados.atualizar(atualizado);
      mostrarAviso(context, 'Prioridade do chamado #${atualizado.id} alterada para ${atualizado.prioridade.label}.');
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
            'Apenas administradores podem acessar o painel administrativo.',
      );
    }

    return Align(
      alignment: Alignment.topLeft,
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 900),
        child: ListView(
          padding: const EdgeInsets.fromLTRB(20, 24, 20, 40),
          children: [
            Row(
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('Painel administrativo', style: tema.headlineMedium),
                      const SizedBox(height: 4),
                      Text(
                        'Gerencie chamados e altere prioridades de atendimento.',
                        style: tema.bodyMedium,
                      ),
                    ],
                  ),
                ),
                const SizedBox(width: 12),
                OutlinedButton.icon(
                  onPressed: _chamados.carregando ? null : _carregar,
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
            if (_chamados.dados == null) const Carregando() else ...[
              if (_chamados.dados!.isEmpty)
                const EstadoVazio(
                  icone: Icons.inbox_outlined,
                  titulo: 'Nenhum chamado disponível',
                  descricao:
                    'Não há chamados pendentes para gerenciar no momento.',
                )
              else ...[
                Text(
                  'Chamados pendentes (${_chamados.dados!.length})',
                  style: tema.titleLarge,
                ),
                const SizedBox(height: 16),
                for (final c in _chamados.dados!)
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
                                  Row(
                                    children: [
                                      Text(
                                        '#${c.id}',
                                        style: Estilos.corpo(
                                            tamanho: 14,
                                            peso: FontWeight.w800,
                                            cor: Cores.creme),
                                      ),
                                      const SizedBox(width: 10),
                                      Expanded(
                                        child: StatusTexto(c.status, tamanho: 15),
                                      ),
                                    ],
                                  ),
                                  const SizedBox(height: 6),
                                  Text(
                                    c.descricao,
                                    maxLines: 2,
                                    overflow: TextOverflow.ellipsis,
                                    style: Estilos.corpo(
                                        tamanho: 14, peso: FontWeight.w600),
                                  ),
                                  Text(
                                    c.endereco,
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                    style: tema.bodyMedium?.copyWith(fontSize: 13),
                                  ),
                                ],
                              ),
                            ),
                            Etiqueta(
                              c.prioridade.label,
                              cor: Cores.prioridade(c.prioridade),
                            ),
                          ],
                        ),
                        const SizedBox(height: 16),
                        Row(
                          children: [
                const Spacer(),
                for (final p in Prioridade.values)
                  if (p != c.prioridade) ...[
                    const SizedBox(width: 8),
                    OutlinedButton(
                      onPressed: () => _mudarPrioridade(c, p),
                      style: OutlinedButton.styleFrom(
                        foregroundColor: Cores.prioridade(p),
                        side: BorderSide(color: Cores.prioridade(p)),
                        minimumSize: const Size(0, 40),
                        padding: const EdgeInsets.symmetric(horizontal: 12),
                      ),
                      child: Text(
                        p.label,
                        style: Estilos.corpo(
                            tamanho: 13, peso: FontWeight.w700),
                      ),
                    ),
                  ],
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
