import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import {
  FormArray,
  FormBuilder,
  FormControl,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Router } from '@angular/router';
import { RecipeService } from '../../core/services/recipe.service';
import { CookingMethod, Difficulty } from '../../core/models/recipe.model';

@Component({
  selector: 'app-recipe-create',
  standalone: true,
  imports: [ReactiveFormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './recipe-create.component.html',
})
export class RecipeCreateComponent {
  private fb = inject(FormBuilder);
  private recipeService = inject(RecipeService);
  private router = inject(Router);

  protected readonly loading = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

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

  protected cancel(): void {
    this.router.navigate(['/receitas']);
  }

  protected submit(): void {
    if (this.form.invalid || this.loading()) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.errorMessage.set(null);

    const v = this.form.getRawValue();
    const tags = v.tagsRaw
      .split(',')
      .map((t) => t.trim())
      .filter(Boolean);

    this.recipeService
      .create({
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
        next: () => this.router.navigate(['/receitas']),
        error: (err) => {
          this.loading.set(false);
          this.errorMessage.set(err?.error?.message ?? 'Não foi possível salvar.');
        },
        complete: () => this.loading.set(false),
      });
  }
}
