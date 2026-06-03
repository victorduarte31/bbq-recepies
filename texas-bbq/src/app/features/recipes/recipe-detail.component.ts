import {
  ChangeDetectionStrategy,
  Component,
  computed,
  effect,
  inject,
  input,
  signal,
} from '@angular/core';
import {
  FormArray,
  FormBuilder,
  FormControl,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { AuthService } from '../../core/auth/auth.service';
import { RecipeService } from '../../core/services/recipe.service';
import {
  CookingMethod,
  Difficulty,
  Recipe,
} from '../../core/models/recipe.model';
import { MethodLabelPipe } from '../../shared/pipes/method-label.pipe';
import { DifficultyLabelPipe } from '../../shared/pipes/difficulty-label.pipe';

@Component({
  selector: 'app-recipe-detail',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, MethodLabelPipe, DifficultyLabelPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './recipe-detail.component.html',
})
export class RecipeDetailComponent {
  private fb = inject(FormBuilder);
  private recipeService = inject(RecipeService);
  private auth = inject(AuthService);
  private router = inject(Router);

  // Vem do router (withComponentInputBinding).
  readonly id = input.required<string>();

  protected readonly recipe = rxResource({
    params: () => this.id(),
    stream: ({ params }) => this.recipeService.get(params),
  });

  protected readonly editing = signal(false);
  protected readonly saving = signal(false);
  protected readonly liking = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

  protected readonly currentUserId = computed(() => this.auth.user()?.id ?? null);

  protected readonly isAuthor = computed(() => {
    const r = this.recipe.value();
    const uid = this.currentUserId();
    return !!r && !!uid && r.authorId === uid;
  });

  protected readonly hasLiked = computed(() => {
    const r = this.recipe.value();
    const uid = this.currentUserId();
    return !!r && !!uid && r.likedBy.includes(uid);
  });

  protected readonly form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.minLength(3)]],
    description: ['', [Validators.required, Validators.minLength(10)]],
    cut: ['', Validators.required],
    method: this.fb.nonNullable.control<CookingMethod>('smoked', Validators.required),
    difficulty: this.fb.nonNullable.control<Difficulty>('medium', Validators.required),
    servings: [4, [Validators.required, Validators.min(1)]],
    prepTimeMin: [15, [Validators.required, Validators.min(0)]],
    cookTimeMin: [60, [Validators.required, Validators.min(0)]],
    imageUrl: [''],
    tagsRaw: [''],
    ingredients: this.fb.nonNullable.array(
      [this.fb.nonNullable.control('', Validators.required)],
      Validators.minLength(1),
    ),
    steps: this.fb.nonNullable.array(
      [this.fb.nonNullable.control('', Validators.required)],
      Validators.minLength(1),
    ),
  });

  constructor() {
    // Mantém o form em sincronia com a receita carregada.
    effect(() => {
      const r = this.recipe.value();
      if (r) this.patchForm(r);
    });
  }

  protected get ingredients(): FormArray<FormControl<string>> {
    return this.form.controls.ingredients;
  }

  protected get steps(): FormArray<FormControl<string>> {
    return this.form.controls.steps;
  }

  protected addIngredient(): void {
    this.ingredients.push(this.fb.nonNullable.control('', Validators.required));
  }

  protected removeIngredient(i: number): void {
    if (this.ingredients.length > 1) this.ingredients.removeAt(i);
  }

  protected addStep(): void {
    this.steps.push(this.fb.nonNullable.control('', Validators.required));
  }

  protected removeStep(i: number): void {
    if (this.steps.length > 1) this.steps.removeAt(i);
  }

  protected showError(field: 'title' | 'description'): boolean {
    const ctrl = this.form.controls[field];
    return ctrl.invalid && (ctrl.dirty || ctrl.touched);
  }

  protected startEdit(): void {
    if (!this.isAuthor()) return;
    const r = this.recipe.value();
    if (r) this.patchForm(r);
    this.errorMessage.set(null);
    this.editing.set(true);
  }

  protected cancelEdit(): void {
    const r = this.recipe.value();
    if (r) this.patchForm(r);
    this.errorMessage.set(null);
    this.editing.set(false);
  }

  protected toggleLike(): void {
    if (this.liking()) return;
    const r = this.recipe.value();
    if (!r) return;
    this.liking.set(true);
    this.recipeService.toggleLike(r.id).subscribe({
      next: (updated) => this.recipe.value.set(updated),
      error: () => {
        // Silencia para não atrapalhar a UX; o estado permanece consistente.
      },
      complete: () => this.liking.set(false),
    });
  }

  protected submit(): void {
    if (this.form.invalid || this.saving()) {
      this.form.markAllAsTouched();
      return;
    }
    const r = this.recipe.value();
    if (!r) return;
    this.saving.set(true);
    this.errorMessage.set(null);

    const v = this.form.getRawValue();
    const tags = v.tagsRaw
      .split(',')
      .map((t) => t.trim())
      .filter(Boolean);

    this.recipeService
      .update(r.id, {
        title: v.title.trim(),
        description: v.description.trim(),
        cut: v.cut.trim(),
        method: v.method,
        difficulty: v.difficulty,
        servings: v.servings,
        prepTimeMin: v.prepTimeMin,
        cookTimeMin: v.cookTimeMin,
        imageUrl: v.imageUrl.trim() || undefined,
        tags,
        ingredients: v.ingredients.map((i) => i.trim()).filter(Boolean),
        steps: v.steps.map((s) => s.trim()).filter(Boolean),
      })
      .subscribe({
        next: (updated) => {
          this.recipe.value.set(updated);
          this.editing.set(false);
        },
        error: (err) => {
          this.errorMessage.set(err?.error?.message ?? 'Não foi possível salvar.');
        },
        complete: () => this.saving.set(false),
      });
  }

  protected back(): void {
    this.router.navigate(['/receitas']);
  }

  private patchForm(r: Recipe): void {
    this.form.patchValue({
      title: r.title,
      description: r.description,
      cut: r.cut,
      method: r.method,
      difficulty: r.difficulty,
      servings: r.servings,
      prepTimeMin: r.prepTimeMin,
      cookTimeMin: r.cookTimeMin,
      imageUrl: r.imageUrl ?? '',
      tagsRaw: r.tags.join(', '),
    });
    this.setArray(this.ingredients, r.ingredients);
    this.setArray(this.steps, r.steps);
  }

  private setArray(arr: FormArray<FormControl<string>>, values: string[]): void {
    arr.clear();
    const list = values.length ? values : [''];
    for (const v of list) {
      arr.push(this.fb.nonNullable.control(v, Validators.required));
    }
  }
}