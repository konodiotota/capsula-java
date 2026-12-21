import 'package:material_ui/material_ui.dart';

import '../../theme/capsula_theme.dart';

/// Selo flutuante do modo demonstração. Fica sobre as telas enquanto os dados
/// são fictícios; tocar nele pede confirmação e encerra a demonstração.
/// Usa [Material] para garantir a presença de ancestrais de tinta (InkWell)
/// e evita [Tooltip] para não depender de Overlay no builder.
class SeloDemo extends StatelessWidget {
  const SeloDemo({super.key, required this.aoSair});

  final VoidCallback aoSair;

  @override
  Widget build(BuildContext context) {
    final tema = Theme.of(context).textTheme;
    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: () => aoSair(),
        borderRadius: BorderRadius.circular(30),
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 9),
          decoration: BoxDecoration(
            color: Cores.painel,
            borderRadius: BorderRadius.circular(30),
            border: Border.all(color: Cores.amarelo),
          ),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Container(
                width: 8,
                height: 8,
                decoration: BoxDecoration(
                    color: Cores.amarelo, shape: BoxShape.circle),
              ),
              const SizedBox(width: 8),
              Text(
                'DEMO',
                style: tema.bodyMedium!
                    .copyWith(fontWeight: FontWeight.w800, color: Cores.amarelo),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
