import {
  HttpErrorResponse,
  HttpEvent,
  HttpInterceptorFn,
  HttpRequest,
  HttpResponse,
} from '@angular/common/http';
import { Observable, delay, of, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { MOCK_RECIPES } from '../mocks/recipes.mock';
import { MOCK_CURIOSITIES } from '../mocks/curiosities.mock';
import { Recipe, RecipeInput } from '../models/recipe.model';
import { AuthResponse, User } from '../models/auth.model';

interface MockUser extends User {
  password: string;
}

const recipes: Recipe[] = [...MOCK_RECIPES];
const users: MockUser[] = [
  {
    id: 'u1',
    name: 'Chef Pitmaster',
    email: 'chef@bbq.tex',
    password: 'churrasco123',
    role: 'pitmaster',
  },
  {
    id: 'u2',
    name: 'Visitante',
    email: 'visitante@bbq.tex',
    password: '123456',
    role: 'user',
  },
];

const LATENCY_MS = 350;

const ok = <T>(body: T): Observable<HttpEvent<T>> =>
  of(new HttpResponse<T>({ status: 200, body })).pipe(delay(LATENCY_MS));

const fail = (status: number, message: string): Observable<never> =>
  throwError(
    () =>
      new HttpErrorResponse({
        status,
        statusText: message,
        error: { message },
      }),
  ).pipe(delay(LATENCY_MS)) as unknown as Observable<never>;

const newId = (): string =>
  `id_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 7)}`;

const fakeJwt = (userId: string): string =>
  // Apenas uma string opaca para simular o token. Não usar em produção.
  btoa(`mock.${userId}.${Date.now()}`);

const stripPassword = (u: MockUser): User => {
  const { password: _password, ...rest } = u;
  return rest;
};

function currentUserId(req: HttpRequest<unknown>): string | null {
  const auth = req.headers.get('Authorization');
  if (!auth?.startsWith('Bearer ')) return null;
  try {
    const [, userId] = atob(auth.slice(7)).split('.');
    return userId ?? null;
  } catch {
    return null;
  }
}

function handle(req: HttpRequest<unknown>): Observable<HttpEvent<unknown>> | null {
  const { url, method } = req;
  const base = environment.apiBaseUrl;
  if (!url.startsWith(base)) return null;

  const path = url.slice(base.length);

  // ---- AUTH ----
  if (path === '/auth/login' && method === 'POST') {
    const { email, password } = (req.body as { email: string; password: string }) ?? {
      email: '',
      password: '',
    };
    const found = users.find(
      (u) => u.email.toLowerCase() === email.toLowerCase() && u.password === password,
    );
    if (!found) return fail(401, 'E-mail ou senha incorretos.');
    const res: AuthResponse = { token: fakeJwt(found.id), user: stripPassword(found) };
    return ok(res);
  }

  if (path === '/auth/register' && method === 'POST') {
    const body = req.body as { name: string; email: string; password: string };
    if (!body?.email || !body?.password || !body?.name) {
      return fail(400, 'Dados de cadastro inválidos.');
    }
    if (users.some((u) => u.email.toLowerCase() === body.email.toLowerCase())) {
      return fail(409, 'Já existe uma conta com este e-mail.');
    }
    const created: MockUser = {
      id: newId(),
      name: body.name,
      email: body.email,
      password: body.password,
      role: 'user',
    };
    users.push(created);
    const res: AuthResponse = { token: fakeJwt(created.id), user: stripPassword(created) };
    return ok(res);
  }

  // ---- RECIPES ----
  if (path === '/recipes' && method === 'GET') {
    return ok([...recipes]);
  }

  const likeMatch = path.match(/^\/recipes\/([^/]+)\/like$/);
  if (likeMatch && method === 'POST') {
    const userId = currentUserId(req);
    if (!userId) return fail(401, 'Sessão inválida.');
    const idx = recipes.findIndex((r) => r.id === likeMatch[1]);
    if (idx === -1) return fail(404, 'Receita não encontrada.');
    const current = recipes[idx];
    const already = current.likedBy.includes(userId);
    const likedBy = already
      ? current.likedBy.filter((u) => u !== userId)
      : [...current.likedBy, userId];
    const updated: Recipe = { ...current, likedBy, likes: likedBy.length + baseLikes(current) };
    recipes[idx] = updated;
    return ok(updated);
  }

  const recipeMatch = path.match(/^\/recipes\/([^/]+)$/);
  if (recipeMatch && method === 'GET') {
    const found = recipes.find((r) => r.id === recipeMatch[1]);
    return found ? ok(found) : fail(404, 'Receita não encontrada.');
  }

  if (recipeMatch && method === 'PUT') {
    const userId = currentUserId(req);
    if (!userId) return fail(401, 'Sessão inválida.');
    const idx = recipes.findIndex((r) => r.id === recipeMatch[1]);
    if (idx === -1) return fail(404, 'Receita não encontrada.');
    if (recipes[idx].authorId !== userId) {
      return fail(403, 'Apenas o autor pode editar esta receita.');
    }
    const body = req.body as RecipeInput;
    const updated: Recipe = { ...recipes[idx], ...body };
    recipes[idx] = updated;
    return ok(updated);
  }

  if (path === '/recipes' && method === 'POST') {
    const userId = currentUserId(req);
    if (!userId) return fail(401, 'Sessão inválida.');
    const body = req.body as RecipeInput;
    const created: Recipe = {
      id: newId(),
      ...body,
      authorId: userId,
      createdAt: new Date().toISOString(),
      likes: 0,
      likedBy: [],
    };
    recipes.unshift(created);
    return ok(created);
  }

  // ---- CURIOSITIES ----
  if (path === '/curiosities' && method === 'GET') {
    return ok([...MOCK_CURIOSITIES]);
  }

  return fail(404, `Rota mock não implementada: ${method} ${path}`);
}

// Preserva o "número inicial" de likes da seed para que o toggle some/diminua a partir dele.
const SEED_LIKES = new Map<string, number>(recipes.map((r) => [r.id, r.likes]));
function baseLikes(r: Recipe): number {
  return SEED_LIKES.get(r.id) ?? 0;
}

export const mockApiInterceptor: HttpInterceptorFn = (req, next) => {
  if (!environment.useMocks) return next(req);
  const handled = handle(req);
  return handled ?? next(req);
};