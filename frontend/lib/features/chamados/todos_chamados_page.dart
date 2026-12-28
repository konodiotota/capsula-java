import 'package:material_ui/material_ui.dart';

import '../../app/dados.dart';
import '../../app/sessao.dart';
import '../../domain/models.dart';
import '../../shared/formatadores.dart';
import '../../shared/widgets/feedback.dart';
import '../../shared/widgets/rota_chamado.dart';
import '../../theme/capsula_theme.dart';

/// Listagem de todos os chamados do sistema, exclusiva do administrador.
///
/// O backend já nega o acesso a CLIENTE e TECNICO; a verificação de perfil
/// aqui controla apenas a apresentação da interface.
class TodosChamadosPage extends StatefulWidget {
  const TodosChamadosPage({super.key});

  @override
  State<TodosChamadosPage> createState() => _TodosChamadosPageState();
}

class _TodosChamadosPageState extends State<TodosChamadosPage> {
  Carga<List<Chamado>> _chamados = const Carga(carregando: true);
  Object? _erro;

  Future<void> _carregar() async {
    setState(() {
      _chamados = Carga(dados: _chamados.dados, carregando: true);
      _erro = null;
    });
    try {
      final lista = await SessaoScope.of(context).gateway.todosChamados();
      if (!mounted) return;
      setState(() => _chamados = Carga(dados: lista));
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
            'Apenas administradores podem consultar todos os chamados.',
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
                      Text(
                        'Todos os chamados',
                        style: tema.headlineMedium,
                      ),
                      const SizedBox(height: 4),
                      Text(
                        'Listagem completa de chamados cadastrados no '
                        'sistema, inclusive os aceitos por outros técnicos.',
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
                  titulo: 'Nenhum chamado cadastrado',
                  descricao:
                      'Não há chamados cadastrados no sistema no momento.',
                )
              else ...[
                Text(
                  'Todos os chamados (${_chamados.dados!.length})',
                  style: tema.titleLarge,
                ),
                const SizedBox(height: 16),
                for (final c in _chamados.dados!)
                  _ItemChamado(chamado: c),
              ],
            ],
          ],
        ),
      ),
    );
  }
}

/// Linha de um chamado na listagem de todos os chamados.
class _ItemChamado extends StatelessWidget {
  const _ItemChamado({required this.chamado});

  final Chamado chamado;

  @override
  Widget build(BuildContext context) {
    final tema = Theme.of(context).textTheme;
    return Container(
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
                          '#${chamado.id}',
                          style: Estilos.corpo(
                              tamanho: 14,
                              peso: FontWeight.w800,
                              cor: Cores.creme),
                        ),
                        const SizedBox(width: 10),
                        Expanded(
                          child: StatusTexto(chamado.status, tamanho: 15),
                        ),
                        if (chamado.criadoEm != null)
                          Padding(
                            padding: const EdgeInsets.only(left: 8),
                            child: Text(
                              chamado.status.encerrado
                                  ? dataHora(chamado.concluidoEm ??
                                      chamado.criadoEm!)
                                  : relativo(chamado.criadoEm!),
                              style: Estilos.corpo(
                                  tamanho: 12, cor: Cores.apagado),
                            ),
                          ),
                      ],
                    ),
                    const SizedBox(height: 6),
                    Text(
                      chamado.descricao,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: Estilos.corpo(
                          tamanho: 14, peso: FontWeight.w600),
                    ),
                    Text(
                      chamado.endereco,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: tema.bodyMedium?.copyWith(fontSize: 13),
                    ),
                  ],
                ),
              ),
              Etiqueta(
                chamado.prioridade.label,
                cor: Cores.prioridade(chamado.prioridade),
              ),
            ],
          ),
          const SizedBox(height: 16),
          Row(
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'Solicitante',
                      style: tema.labelMedium,
                    ),
                    const SizedBox(height: 2),
                    Text(
                      chamado.solicitante.nome,
                      style: Estilos.mono(tamanho: 14),
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 24),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'T\u00e9cnico',
                      style: tema.labelMedium,
                    ),
                    const SizedBox(height: 2),
                    Text(
                      chamado.tecnico?.nome ??
                          'Aguardando um t\u00e9cnico aceitar',
                      style: chamado.tecnico == null
                          ? Estilos.corpo(
                              tamanho: 14, cor: Cores.apagado)
                          : Estilos.mono(tamanho: 14),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
