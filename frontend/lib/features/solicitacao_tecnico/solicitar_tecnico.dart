import 'package:material_ui/material_ui.dart';

import '../../app/sessao.dart';
import '../../domain/models.dart';
import '../../shared/formatadores.dart';
import '../../shared/widgets/feedback.dart';
import '../../theme/capsula_theme.dart';

/// Tela para o cliente solicitar acesso de técnico.
///
/// Apenas usuários com perfil [Perfil.cliente] podem enviar a solicitação.
/// O backend valida novamente o perfil e regras de negócio (Somente HTTP).
class SolicitarTecnicoPage extends StatefulWidget {
  const SolicitarTecnicoPage({super.key});

  @override
  State<SolicitarTecnicoPage> createState() => _SolicitarTecnicoPageState();
}

class _SolicitarTecnicoPageState extends State<SolicitarTecnicoPage> {
  bool _enviando = false;
  String? _erro;
  String? _sucesso;

  Future<void> _solicitar() async {
    setState(() {
      _enviando = true;
      _erro = null;
      _sucesso = null;
    });
    try {
      await SessaoScope.of(context).gateway.solicitarAcessoTecnico();
      if (!mounted) return;
      setState(() => _sucesso =
          'Solicitação enviada com sucesso. Aguarde a aprovação de um administrador.');
    } catch (e) {
      if (mounted) setState(() => _erro = mensagemDeErro(e));
    } finally {
      if (mounted) setState(() => _enviando = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final usuario = SessaoScope.of(context).usuario!;
    final tema = Theme.of(context).textTheme;
    final podeSolicitar = usuario.perfil == Perfil.cliente;

    return Align(
      alignment: Alignment.topLeft,
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 640),
        child: ListView(
          padding: const EdgeInsets.fromLTRB(20, 24, 20, 40),
          children: [
            Text('Solicitar acesso de técnico', style: tema.headlineMedium),
            const SizedBox(height: 24),
            Container(
              padding: const EdgeInsets.all(20),
              decoration: BoxDecoration(
                color: Cores.painel,
                borderRadius: BorderRadius.circular(raioFolha),
                border: Border.all(color: Cores.borda),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Torne-se um técnico',
                    style: tema.titleLarge,
                  ),
                  const SizedBox(height: 12),
                  Text(
                    'Envie uma solicitação para que um administrador avalie '
                        'seu perfil e libere o acesso ao atendimento de chamados.',
                    style: tema.bodyMedium,
                  ),
                  const SizedBox(height: 20),
                  const Divider(),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Iniciais(iniciais(usuario.nome), tamanho: 60),
                      const SizedBox(width: 16),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(usuario.nome, style: tema.titleMedium),
                            const SizedBox(height: 4),
                            Text(
                              'Perfil atual: ${usuario.perfil.label}',
                              style: Estilos.corpo(
                                  tamanho: 14, cor: Cores.suave),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ],
              ),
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
                  _erro!,
                  style: tema.bodyMedium?.copyWith(color: Cores.texto),
                ),
              ),
              const SizedBox(height: 16),
            ],
            if (_sucesso != null) ...[
              Container(
                padding: const EdgeInsets.all(14),
                decoration: BoxDecoration(
                  color: Cores.visto.withValues(alpha: .1),
                  border: Border(
                    left: BorderSide(color: Cores.visto, width: 4),
                  ),
                ),
                child: Text(
                  _sucesso!,
                  style: tema.bodyMedium?.copyWith(color: Cores.texto),
                ),
              ),
              const SizedBox(height: 16),
            ],
            if (podeSolicitar) ...[
              Align(
                alignment: Alignment.centerLeft,
                child: FilledButton(
                  onPressed: _enviando ? null : _solicitar,
                  child: _enviando
                      ? SizedBox.square(
                          dimension: 22,
                          child: CircularProgressIndicator(
                            strokeWidth: 3,
                            color: Cores.sobreBrasa,
                          ),
                        )
                      : const Text('Enviar solicitação'),
                ),
              ),
              const SizedBox(height: 12),
              TextButton(
                onPressed: null,
                child: Text(
                  'Após o envio, aguarde a análise de um administrador. '
                  'Você será notificado quando a solicitação for aprovada ou rejeitada.',
                  style: Estilos.corpo(
                      tamanho: 13, cor: Cores.apagado),
                ),
              ),
            ] else ...[
              Align(
                alignment: Alignment.centerLeft,
                child: OutlinedButton.icon(
                  onPressed: null,
                  icon: const Icon(Icons.info_outline),
                  label: const Text(
                    'Apenas clientes podem solicitar acesso de técnico.',
                  ),
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }
}
