import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-about',
  standalone: true,
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './about.component.html',
})
export class AboutComponent {
  protected readonly pillars = [
    {
      icon: '🔥',
      title: 'Fogo lento',
      body: 'A paciência é metade da receita. Baixa temperatura, muita fumaça, sabor inigualável.',
    },
    {
      icon: '🪵',
      title: 'Madeira de verdade',
      body: 'Carvalho, nogueira e pecan: o tempero invisível que define o gosto autêntico.',
    },
    {
      icon: '🤝',
      title: 'Comunidade',
      body: 'Compartilhar técnicas é parte da cultura. Aqui, ninguém come sozinho.',
    },
  ];
}
