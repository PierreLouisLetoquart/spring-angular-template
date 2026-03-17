import { JsonPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal, OnInit } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { forkJoin, catchError, of } from 'rxjs';

@Component({
  selector: 'app-root',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [RouterOutlet, JsonPipe],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  private readonly http = inject(HttpClient);
  protected readonly status = signal<Record<string, unknown> | null>(null);

  ngOnInit(): void {
    forkJoin({
      api: this.http
        .get('/api/hello', { responseType: 'text' })
        .pipe(catchError(() => of('unreachable'))),
      health: this.http
        .get<Record<string, unknown>>('/actuator/health')
        .pipe(catchError(() => of({ status: 'unreachable' }))),
    }).subscribe((res) => {
      this.status.set({
        api: res.api,
        health: res.health,
      });
    });
  }
}
