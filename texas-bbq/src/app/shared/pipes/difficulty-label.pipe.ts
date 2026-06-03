import { Pipe, PipeTransform } from '@angular/core';
import { Difficulty } from '../../core/models/recipe.model';

const LABELS: Record<Difficulty, string> = {
  easy: 'Fácil',
  medium: 'Médio',
  hard: 'Difícil',
};

@Pipe({ name: 'difficultyLabel', standalone: true })
export class DifficultyLabelPipe implements PipeTransform {
  transform(value: Difficulty): string {
    return LABELS[value] ?? value;
  }
}
