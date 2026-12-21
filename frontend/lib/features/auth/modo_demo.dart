import 'package:material_ui/material_ui.dart';

import '../../app/sessao.dart';
import '../../domain/gateway_ficticio.dart';
import '../../shared/widgets/feedback.dart';

/// Botão da tela de login que abre o modo demonstração: a interface roda com
/// dados fictícios, sem o backend.
class BotaoModoDemo extends StatefulWidget {
  const BotaoModoDemo({super.key});

  @override
  State<BotaoModoDemo> createState() => _BotaoModoDemoState();
}

class _BotaoModoDemoState extends State<BotaoModoDemo> {
  bool _entrando = false;

  Future<void> _escolherPersona() async {
    final persona = await showDialog<PersonaDemo>(
      context: context,
      builder: (context) => const _DialogoPersona(),
    );
    if (persona == null || !mounted) return;
    setState(() => _entrando = true);
    try {
      await SessaoScope.of(context).entrarDemonstracao(persona);
    } catch (e) {
      if (mounted) mostrarAviso(context, mensagemDeErro(e));
    } finally {
      if (mounted) setState(() => _entrando = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return TextButton.icon(
      onPressed: _entrando ? null : _escolherPersona,
      icon: _entrando
          ? const SizedBox.square(
              dimension: 16,
              child: CircularProgressIndicator(strokeWidth: 2),
            )
          : const Icon(Icons.theater_comedy_outlined, size: 18),
      label: const Text('Modo demonstração'),
    );
  }
}

class _DialogoPersona extends StatelessWidget {
  const _DialogoPersona();

  @override
  Widget build(BuildContext context) {
    final tema = Theme.of(context).textTheme;
    return AlertDialog(
      title: Text('Modo demonstração', style: tema.titleLarge),
      content: Text(
        'A interface roda com dados fictícios, guardados só na memória — '
        'nada é enviado a um servidor. Escolha com qual perfil entrar:',
        style: tema.bodyMedium,
      ),
      actions: [
        Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            FilledButton.icon(
              onPressed: () => Navigator.of(context).pop(PersonaDemo.cliente),
              icon: const Icon(Icons.person_outline),
              label: const Text('Entrar como cliente'),
            ),
            const SizedBox(height: 10),
            FilledButton.icon(
              onPressed: () => Navigator.of(context).pop(PersonaDemo.tecnico),
              icon: const Icon(Icons.engineering_outlined),
              label: const Text('Entrar como técnico'),
            ),
            const SizedBox(height: 4),
            TextButton(
              onPressed: () => Navigator.of(context).pop(),
              child: const Text('Voltar'),
            ),
          ],
        ),
      ],
    );
  }
}
