import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    canMatch: [guestGuard],
    loadComponent: () =>
      import('./features/auth/login.component').then((m) => m.LoginComponent),
    title: 'Entrar — Texas BBQ',
  },
  {
    path: 'cadastro',
    canMatch: [guestGuard],
    loadComponent: () =>
      import('./features/auth/register.component').then((m) => m.RegisterComponent),
    title: 'Criar conta — Texas BBQ',
  },
  {
    path: '',
    canMatch: [authGuard],
    loadComponent: () =>
      import('./layout/main-layout.component').then((m) => m.MainLayoutComponent),
    children: [
      {
        path: 'receitas',
        loadComponent: () =>
          import('./features/recipes/recipe-list.component').then(
            (m) => m.RecipeListComponent,
          ),
        title: 'Receitas — Texas BBQ',
      },
      {
        path: 'cadastrar',
        loadComponent: () =>
          import('./features/recipes/recipe-create.component').then(
            (m) => m.RecipeCreateComponent,
          ),
        title: 'Cadastrar receita — Texas BBQ',
      },
      {
        path: 'receitas/:id',
        loadComponent: () =>
          import('./features/recipes/recipe-detail.component').then(
            (m) => m.RecipeDetailComponent,
          ),
        title: 'Detalhes da receita — Texas BBQ',
      },
      {
        path: 'curiosidades',
        loadComponent: () =>
          import('./features/curiosities/curiosities.component').then(
            (m) => m.CuriositiesComponent,
          ),
        title: 'Curiosidades — Texas BBQ',
      },
      {
        path: 'sobre',
        loadComponent: () =>
          import('./features/about/about.component').then((m) => m.AboutComponent),
        title: 'Sobre — Texas BBQ',
      },
      { path: '', pathMatch: 'full', redirectTo: 'receitas' },
    ],
  },
  { path: '**', redirectTo: '' },
];
