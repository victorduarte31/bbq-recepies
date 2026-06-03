import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Recipe, RecipeInput } from '../models/recipe.model';

@Injectable({ providedIn: 'root' })
export class RecipeService {
  private http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/recipes`;

  list(): Observable<Recipe[]> {
    return this.http.get<Recipe[]>(this.url);
  }

  get(id: string): Observable<Recipe> {
    return this.http.get<Recipe>(`${this.url}/${id}`);
  }

  create(payload: RecipeInput): Observable<Recipe> {
    return this.http.post<Recipe>(this.url, payload);
  }

  update(id: string, payload: RecipeInput): Observable<Recipe> {
    return this.http.put<Recipe>(`${this.url}/${id}`, payload);
  }

  toggleLike(id: string): Observable<Recipe> {
    return this.http.post<Recipe>(`${this.url}/${id}/like`, {});
  }
}