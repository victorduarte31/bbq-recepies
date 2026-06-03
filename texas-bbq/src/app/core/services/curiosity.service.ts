import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Curiosity } from '../models/curiosity.model';

@Injectable({ providedIn: 'root' })
export class CuriosityService {
  private http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/curiosities`;

  list(): Observable<Curiosity[]> {
    return this.http.get<Curiosity[]>(this.url);
  }
}
