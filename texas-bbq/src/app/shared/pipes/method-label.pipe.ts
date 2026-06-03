import { Pipe, PipeTransform } from '@angular/core';
import { CookingMethod } from '../../core/models/recipe.model';

const LABELS: Record<CookingMethod, string> = {
  smoked: 'Defumado',
  grilled: 'Grelhado',
  pit: 'Pit',
  'reverse-sear': 'Reverse Sear',
};

@Pipe({ name: 'methodLabel', standalone: true })
export class MethodLabelPipe implements PipeTransform {
  transform(value: CookingMethod): string {
    return LABELS[value] ?? value;
  }
}
