import { Component, OnInit, signal, inject, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { NgxDatatableModule } from '@swimlane/ngx-datatable';
import { FestivosApi } from '../../services/festivos-api';
import { Pais } from '../../models/pais';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatCardModule,
    MatProgressSpinnerModule,
    NgxDatatableModule,
  ],
  template: `
    <div class="container">
      <h1>Consulta de Festivos</h1>

      <mat-card class="card">
        <mat-card-title>Verificar si una fecha es festivo</mat-card-title>
        <mat-card-content>
          <form [formGroup]="fechaForm" (ngSubmit)="onValidarFecha()" class="form-grid">
            <mat-form-field appearance="outline">
              <mat-label>País</mat-label>
              <mat-select formControlName="paisId" required>
                <mat-option *ngFor="let p of paises()" [value]="p.id">{{ p.nombre }}</mat-option>
              </mat-select>
            </mat-form-field>

            <mat-form-field appearance="outline">
              <mat-label>Fecha</mat-label>
              <input matInput type="date" formControlName="fecha" required />
            </mat-form-field>

            <button mat-raised-button color="primary" type="submit" [disabled]="fechaForm.invalid || loading()">
              Verificar
            </button>
          </form>

          <div class="result" *ngIf="resultadoFecha() as res">
            <span [class.ok]="res.festivo" [class.nok]="!res.festivo">
              {{ res.fecha }} {{ res.festivo ? 'ES festivo' : 'NO es festivo' }}
            </span>
          </div>
        </mat-card-content>
      </mat-card>

      <mat-card class="card">
        <mat-card-title>Listar festivos por año</mat-card-title>
        <mat-card-content>
          <form [formGroup]="anioForm" (ngSubmit)="onListarAnio()" class="form-grid">
            <mat-form-field appearance="outline">
              <mat-label>País</mat-label>
              <mat-select formControlName="paisId" required>
                <mat-option *ngFor="let p of paises()" [value]="p.id">{{ p.nombre }}</mat-option>
              </mat-select>
            </mat-form-field>

            <mat-form-field appearance="outline">
              <mat-label>Año</mat-label>
              <input matInput type="number" formControlName="anio" min="1900" max="2100" required />
            </mat-form-field>

            <button mat-raised-button color="primary" type="submit" [disabled]="anioForm.invalid || loading()">
              Listar
            </button>
          </form>

          <ngx-datatable
            class="material striped"
            [rows]="filasTabla()"
            [columnMode]="'force'"
            [headerHeight]="50"
            [footerHeight]="50"
            [rowHeight]="48">
            <ngx-datatable-column name="#" [width]="60" [sortable]="false">
              <ng-template let-rowIndex="rowIndex" ngx-datatable-cell-template>
                {{ rowIndex + 1 }}
              </ng-template>
            </ngx-datatable-column>
            <ngx-datatable-column name="Fecha (ISO)">
              <ng-template let-row="row" ngx-datatable-cell-template>
                {{ row.fecha }}
              </ng-template>
            </ngx-datatable-column>
          </ngx-datatable>
        </mat-card-content>
      </mat-card>

      <div class="spinner" *ngIf="loading()">
        <mat-progress-spinner mode="indeterminate"></mat-progress-spinner>
      </div>
    </div>
  `,
  styles: `
    .container { max-width: 960px; margin: 24px auto; padding: 0 16px; }
    .card { margin-bottom: 24px; }
    .form-grid { display: grid; grid-template-columns: 1fr 1fr auto; gap: 16px; align-items: end; }
    .result { margin-top: 12px; font-weight: 600; }
    .ok { color: #2e7d32; }
    .nok { color: #c62828; }
    .spinner { position: fixed; bottom: 16px; right: 16px; }
  `,
})
export class Home implements OnInit {
  private readonly api = inject(FestivosApi);
  private readonly fb = inject(FormBuilder);

  paises = signal<Pais[]>([]);
  loading = signal(false);
  resultadoFecha = signal<{ festivo: boolean; fecha: string } | null>(null);
  fechasAnio = signal<string[]>([]);
  filasTabla = computed(() => this.fechasAnio().map((f) => ({ fecha: f })));

  fechaForm = this.fb.group({
    paisId: [null as number | null, Validators.required],
    fecha: [this.hoyISO(), Validators.required],
  });

  anioForm = this.fb.group({
    paisId: [null as number | null, Validators.required],
    anio: [new Date().getFullYear(), [Validators.required, Validators.min(1900), Validators.max(2100)]],
  });

  ngOnInit(): void {
    this.cargarPaises();
  }

  cargarPaises() {
    this.loading.set(true);
    this.api.listarPaises().subscribe({
      next: (p) => {
        this.paises.set(p);
        // Autoseleccionar el primer país si existe
        if (p.length) {
          this.fechaForm.patchValue({ paisId: p[0].id });
          this.anioForm.patchValue({ paisId: p[0].id });
        }
      },
      error: () => {},
      complete: () => this.loading.set(false),
    });
  }

  onValidarFecha() {
    if (this.fechaForm.invalid) return;
    const { paisId, fecha } = this.fechaForm.value;
    if (paisId == null || !fecha) return;
    this.loading.set(true);
    this.api.validarFestivo(paisId, fecha).subscribe({
      next: (res) => this.resultadoFecha.set(res),
      error: () => this.resultadoFecha.set(null),
      complete: () => this.loading.set(false),
    });
  }

  onListarAnio() {
    if (this.anioForm.invalid) return;
    const { paisId, anio } = this.anioForm.value;
    if (paisId == null || !anio) return;
    this.loading.set(true);
    this.api.listarFestivosPorAnio(paisId, anio).subscribe({
      next: (fechas) => this.fechasAnio.set(fechas),
      error: () => this.fechasAnio.set([]),
      complete: () => this.loading.set(false),
    });
  }

  private hoyISO(): string {
    const d = new Date();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${m}-${day}`;
    
  }
}
