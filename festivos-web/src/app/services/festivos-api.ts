import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Pais } from '../models/pais';
import { ValidacionResponse } from '../models/validacion-response';

@Injectable({
  providedIn: 'root',
})
export class FestivosApi {
  private readonly http = inject(HttpClient);
  // Use backend-relative URL when served from Spring Boot; use localhost in Angular dev server
  private readonly baseUrl = (typeof window !== 'undefined' && window.location?.port === '4200')
    ? 'http://localhost:8080/api'
    : '/api';

  listarPaises(): Observable<Pais[]> {
    return this.http.get<Pais[]>(`${this.baseUrl}/paises`);
  }

  validarFestivo(paisId: number, fechaISO: string): Observable<ValidacionResponse> {
    const params = new HttpParams().set('paisId', paisId).set('fecha', fechaISO);
    return this.http.get<ValidacionResponse>(`${this.baseUrl}/festivos/validar`, { params });
  }

  listarFestivosPorAnio(paisId: number, anio: number): Observable<string[]> {
    const params = new HttpParams().set('paisId', paisId).set('anio', anio);
    return this.http.get<string[]>(`${this.baseUrl}/festivos/listar`, { params });
  }
}
