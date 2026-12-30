import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { bootstrapApplication } from '@angular/platform-browser';
import { HttpClient, provideHttpClient } from '@angular/common/http';

@Component({
  selector: 'app-root', standalone: true, imports: [FormsModule, DatePipe],
  template: `
  <main>
  <h1>Mes candidatures</h1>
  <p class="sub">{{ items.length }} candidature(s) suivie(s)</p>
  @if (error) { <p class="msg" role="alert">{{ error }}</p> }
  <form class="add" (ngSubmit)="create()">
    <input name="company" [(ngModel)]="company" placeholder="Entreprise" aria-label="Entreprise">
    <input name="position" [(ngModel)]="position" placeholder="Poste" aria-label="Poste">
    <button type="submit" [disabled]="!company.trim() || !position.trim()">Ajouter la candidature</button>
  </form>
  <div class="board">
    @for (col of columns; track col.id) {
      <section [style.--c]="col.color">
        <h2>{{ col.label }} <span>{{ of(col.id).length }}</span></h2>
        @for (a of of(col.id); track a.id) {
          <article>
            <div><strong>{{ a.company }}</strong><br>{{ a.position }}</div>
            <small>Dernier contact : {{ a.lastContact | date:'dd/MM/yyyy' }}</small>
            @if (a.reminderDue) { <div class="due">Relance à faire<br><button (click)="setStatus(a, a.status)">J’ai relancé</button></div> }
            <div class="tools">
              <select [ngModel]="a.status" (ngModelChange)="setStatus(a, $event)" aria-label="Déplacer vers">
                @for (o of columns; track o.id) { <option [value]="o.id">{{ o.label }}</option> }
              </select>
              <label class="file">{{ a.hasCv ? 'Remplacer le CV' : 'Ajouter un CV' }}<input type="file" accept="application/pdf" (change)="upload(a, $event)"></label>
            </div>
            @if (a.hasCv) { <a [href]="'/api/applications/' + a.id + '/cv'">Télécharger le CV</a> }
          </article>
        } @empty { <p class="empty">Aucune candidature ici.</p> }
      </section>
    }
  </div>
  </main>`
})
class App {
  http = inject(HttpClient);
  items: any[] = []; company = ''; position = ''; error = '';
  columns = [
    { id: 'SENT', label: 'Envoyée', color: '#3b6fd8' }, { id: 'INTERVIEW', label: 'Entretien', color: '#d68a00' },
    { id: 'ACCEPTED', label: 'Acceptée', color: '#1f8a5b' }, { id: 'REJECTED', label: 'Refusée', color: '#8b8796' }];
  of(status: string) { return this.items.filter(a => a.status === status); }
  constructor() { this.load(); }
  fail = () => this.error = 'Action impossible. Vérifiez le fichier (PDF, 5 Mo maximum) et le serveur.';
  load() { this.http.get<any[]>('/api/applications').subscribe({ next: r => this.items = r, error: this.fail }); }
  done = { next: () => { this.error = ''; this.load(); }, error: this.fail };
  create() {
    this.http.post('/api/applications', { company: this.company, position: this.position })
      .subscribe({ next: () => { this.company = this.position = ''; this.done.next(); }, error: this.fail });
  }
  setStatus(a: any, status: string) { this.http.put(`/api/applications/${a.id}/status/${status}`, null).subscribe(this.done); }
  upload(a: any, event: Event) {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    const data = new FormData();
    data.append('file', file);
    this.http.post(`/api/applications/${a.id}/cv`, data).subscribe(this.done);
  }
}
bootstrapApplication(App, { providers: [provideHttpClient()] });
