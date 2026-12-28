import 'package:material_ui/material_ui.dart';

import '../../theme/capsula_theme.dart';

/// Cápsula feita de blocos de pixel, ao lado do nome.
class Marca extends StatelessWidget {
  const Marca({super.key, this.tamanho = 24});

  final double tamanho;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      label: 'Capsula',
      excludeSemantics: true,
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Image.asset(
            'assets/iconcapsula.png',
            width: tamanho * 1.75,
            height: tamanho * 0.7,
            fit: BoxFit.contain,
          ),
          SizedBox(width: tamanho * 0.45),
          Text('Capsula', style: Estilos.titulo(tamanho: tamanho * 1.05)),
        ],
      ),
    );
  }
}
