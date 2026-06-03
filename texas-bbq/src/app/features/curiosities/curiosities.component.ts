import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { CuriosityService } from '../../core/services/curiosity.service';

@Component({
  selector: 'app-curiosities',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './curiosities.component.html',
})
export class CuriositiesComponent {
  private service = inject(CuriosityService);

  protected readonly data = rxResource({
    stream: () => this.service.list(),
  });
}
