import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe, JsonPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { BankApi } from './core/api';
import { auth } from './core/auth';
import {
  ACTION_LABEL, Beneficiary, ChatMessage, NEXT_STATUS, STATUS_LABEL, StoredEvent, Transfer, TransferStatus,
} from './core/models';

type Tab = 'dashboard' | 'beneficiaires' | 'virements' | 'assistant';

@Component({
  selector: 'app-root',
  imports: [FormsModule, DecimalPipe, DatePipe, JsonPipe],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private api = inject(BankApi);
  auth = auth;
  STATUS_LABEL = STATUS_LABEL;
  ACTION_LABEL = ACTION_LABEL;
  NEXT_STATUS = NEXT_STATUS;
  statuses: TransferStatus[] = ['PENDING', 'EXECUTED', 'REJECTED', 'CANCELED'];

  tab = signal<Tab>('dashboard');
  beneficiaries = signal<Beneficiary[]>([]);
  transfers = signal<Transfer[]>([]);
  message = signal<{ ok: boolean; text: string } | null>(null);
  events = signal<{ title: string; list: StoredEvent[] } | null>(null);
  tools = signal<string[]>([]);
  chat = signal<ChatMessage[]>([{ from: 'bot', text: 'Bonjour, je peux vous renseigner sur vos bénéficiaires et vos virements.' }]);
  thinking = signal(false);
  private conversationId: string | null = null;

  keyword = '';
  statusFilter = '';
  question = '';
  editingId: string | null = null;

  executed = computed(() => this.transfers().filter(t => t.status === 'EXECUTED'));
  pending = computed(() => this.transfers().filter(t => t.status === 'PENDING'));
  totalExecuted = computed(() => this.executed().reduce((s, t) => s + t.montant, 0));
  name = (id: string) => { const b = this.beneficiaries().find(x => x.id === id); return b ? `${b.prenom} ${b.nom}` : id; };
  count = (s: TransferStatus) => this.transfers().filter(t => t.status === s).length;

  // formulaires
  newBeneficiary = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
  newTransfer = { beneficiaryId: '', ribSource: '007180000111222333444594', montant: 500, description: '', type: 'NORMAL' };

  constructor() { this.refresh(); }

  show(t: Tab) {
    this.tab.set(t);
    this.refresh();
    if (t === 'assistant' && this.tools().length === 0) {
      this.api.tools().subscribe({ next: v => this.tools.set(v), error: e => this.fail(e) });
    }
  }

  refresh() {
    this.api.beneficiaries(this.keyword).subscribe({ next: v => this.beneficiaries.set(v), error: e => this.fail(e) });
    this.api.transfers(this.statusFilter).subscribe({ next: v => this.transfers.set(v), error: e => this.fail(e) });
  }

  // ------------------------------------------------------------ bénéficiaires
  saveBeneficiary() {
    const req = this.editingId
      ? this.api.updateBeneficiary(this.editingId, this.newBeneficiary as any)
      : this.api.createBeneficiary(this.newBeneficiary as any);
    req.subscribe({
      next: (r: any) => {
        this.ok(this.editingId ? `Bénéficiaire ${this.editingId} modifié (BeneficiaryUpdatedEvent)` : `Bénéficiaire ${r.id} créé (BeneficiaryCreatedEvent)`);
        this.cancelEdit();
        this.later();
      },
      error: e => this.fail(e),
    });
  }

  edit(b: Beneficiary) {
    this.editingId = b.id;
    this.newBeneficiary = { nom: b.nom, prenom: b.prenom, rib: b.rib, type: b.type };
  }

  cancelEdit() {
    this.editingId = null;
    this.newBeneficiary = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
  }

  remove(b: Beneficiary) {
    if (!confirm(`Supprimer ${b.prenom} ${b.nom} ?`)) return;
    this.api.deleteBeneficiary(b.id).subscribe({ next: () => { this.ok(`Bénéficiaire ${b.id} supprimé`); this.later(); }, error: e => this.fail(e) });
  }

  // ---------------------------------------------------------------- virements
  createTransfer() {
    this.api.createTransfer(this.newTransfer).subscribe({
      next: r => {
        this.ok(`Virement ${r.id} créé` + (this.newTransfer.type === 'INSTANTANE' ? ' et exécuté immédiatement' : ' (en attente)'));
        this.newTransfer = { ...this.newTransfer, montant: 500, description: '' };
        this.later();
      },
      error: e => this.fail(e),
    });
  }

  move(t: Transfer, target: TransferStatus) {
    let reason = '';
    if (target === 'REJECTED') {
      const r = prompt('Motif du rejet', 'Rejeté par la banque');
      if (r === null) return;
      reason = r;
    }
    this.api.changeStatus(t.id, target, reason).subscribe({
      next: () => { this.ok(`Virement ${t.id} : ${STATUS_LABEL[t.status]} → ${STATUS_LABEL[target]}`); this.later(); },
      error: e => this.fail(e),
    });
  }

  // ---------------------------------------------------------------- assistant
  ask(text?: string) {
    const q = (text ?? this.question).trim();
    if (!q || this.thinking()) return;
    this.chat.update(m => [...m, { from: 'user', text: q }]);
    this.question = '';
    this.thinking.set(true);
    this.api.chat(q, this.conversationId).subscribe({
      next: r => { this.conversationId = r.conversationId; this.chat.update(m => [...m, { from: 'bot', text: r.answer }]); this.thinking.set(false); },
      error: (e: HttpErrorResponse) => {
        this.chat.update(m => [...m, { from: 'bot', text: e.error?.error ?? e.message, error: true }]);
        this.thinking.set(false);
      },
    });
  }

  // ------------------------------------------------------------ event store
  showEvents(kind: 'beneficiaries' | 'transfers', id: string, title: string) {
    this.api.events(kind, id).subscribe({ next: list => this.events.set({ title, list }), error: e => this.fail(e) });
  }

  /** la projection (partie Query) est mise à jour de façon asynchrone : on relit après un court délai */
  private later() { setTimeout(() => this.refresh(), 700); }
  private ok(text: string) { this.message.set({ ok: true, text }); }
  private fail(e: HttpErrorResponse) {
    const text = e.error?.error ?? e.error?.message ?? (e.status === 403 ? 'Accès refusé : rôle ADMIN requis' : e.message);
    this.message.set({ ok: false, text });
  }
}
