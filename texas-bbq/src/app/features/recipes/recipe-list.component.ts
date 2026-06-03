import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { RecipeService } from '../../core/services/recipe.service';
import { CookingMethod } from '../../core/models/recipe.model';
import { MethodLabelPipe } from '../../shared/pipes/method-label.pipe';
import { DifficultyLabelPipe } from '../../shared/pipes/difficulty-label.pipe';

type MethodFilter = 'all' | CookingMethod;
type SortOption = 'recent' | 'likes';

@Component({
  selector: 'app-recipe-list',
  standalone: true,
  imports: [FormsModule, RouterLink, MethodLabelPipe, DifficultyLabelPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './recipe-list.component.html',
})
export class RecipeListComponent {
  private recipeService = inject(RecipeService);

  protected readonly recipes = rxResource({
    stream: () => this.recipeService.list(),
  });

  protected readonly search = signal('');
  protected readonly methodFilter = signal<MethodFilter>('all');
  protected readonly sortBy = signal<SortOption>('recent');

  protected readonly methodFilters: { value: MethodFilter; label: string }[] = [
    { value: 'all', label: 'Todos' },
    { value: 'smoked', label: 'Defumado' },
    { value: 'grilled', label: 'Grelhado' },
    { value: 'pit', label: 'Pit' },
    { value: 'reverse-sear', label: 'Reverse Sear' },
  ];

  protected readonly sortOptions: { value: SortOption; label: string }[] = [
    { value: 'recent', label: 'Mais recentes' },
    { value: 'likes', label: 'Mais curtidas' },
  ];

  protected readonly filtered = computed(() => {
    const all = this.recipes.value() ?? [];
    const term = this.search().trim().toLowerCase();
    const method = this.methodFilter();
    const sort = this.sortBy();

    const list = all.filter((r) => {
      const methodOk = method === 'all' || r.method === method;
      const termOk =
        !term ||
        r.title.toLowerCase().includes(term) ||
        r.description.toLowerCase().includes(term) ||
        r.cut.toLowerCase().includes(term) ||
        r.tags.some((t) => t.toLowerCase().includes(term));
      return methodOk && termOk;
    });

    // Cria uma cópia antes de ordenar para não mutar o estado do resource.
    return [...list].sort((a, b) => {
      if (sort === 'likes') return b.likes - a.likes;
      return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
    });
  });
}