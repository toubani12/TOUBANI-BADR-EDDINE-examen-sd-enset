import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Beneficiary, StoredEvent, Transfer, TransferStatus } from './models';

/** Tous les appels passent par la gateway (/api -> gateway-service:8080). Commandes et requêtes sont séparées (CQRS). */
@Injectable({ providedIn: 'root' })
export class BankApi {
  private http = inject(HttpClient);

  // ---- Beneficiary-Service
  beneficiaries(keyword = ''): Observable<Beneficiary[]> {
    return this.http.get<Beneficiary[]>('/api/beneficiaries/queries', { params: { keyword } });
  }
  createBeneficiary(b: Partial<Beneficiary>) { return this.http.post<{ id: string }>('/api/beneficiaries/commands', b); }
  updateBeneficiary(id: string, b: Partial<Beneficiary>) { return this.http.put('/api/beneficiaries/commands/' + id, b); }
  deleteBeneficiary(id: string) { return this.http.delete('/api/beneficiaries/commands/' + id); }

  // ---- Transfer-Service
  transfers(status = ''): Observable<Transfer[]> {
    return this.http.get<Transfer[]>('/api/transfers/queries', { params: { status } });
  }
  createTransfer(t: any) { return this.http.post<{ id: string }>('/api/transfers/commands', t); }
  changeStatus(id: string, target: TransferStatus, reason = '') {
    const action = target === 'EXECUTED' ? 'execute' : target === 'REJECTED' ? 'reject' : 'cancel';
    return this.http.put(`/api/transfers/commands/${id}/${action}`, target === 'REJECTED' ? { reason } : {});
  }

  // ---- Chatbot-Service (MCP)
  chat(message: string, conversationId: string | null) {
    return this.http.post<{ conversationId: string; answer: string }>('/api/chat', { message, conversationId });
  }
  tools(): Observable<string[]> { return this.http.get<string[]>('/api/chat/tools'); }

  // ---- Event Store (Axon Server)
  events(kind: 'beneficiaries' | 'transfers', id: string): Observable<StoredEvent[]> {
    return this.http.get<StoredEvent[]>(`/api/${kind}/commands/${id}/events`);
  }
}
