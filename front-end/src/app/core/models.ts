export type PersonType = 'PHYSIQUE' | 'MORALE';
export type TransferType = 'NORMAL' | 'INSTANTANE';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Beneficiary { id: string; nom: string; prenom: string; rib: string; type: PersonType; createdAt: string; updatedAt: string; }
export interface Transfer {
  id: string; beneficiaryId: string; ribSource: string; montant: number; description: string; date: string;
  type: TransferType; status: TransferStatus; updatedAt: string; rejectionReason: string | null;
}
export interface StoredEvent { sequence: number; type: string; aggregateType: string; timestamp: string; payload: any; }
export interface ChatMessage { from: 'user' | 'bot'; text: string; error?: boolean; }

/** Transitions autorisées par les règles métier (identiques à TransferStatus côté backend). */
export const NEXT_STATUS: Record<TransferStatus, TransferStatus[]> = {
  PENDING: ['EXECUTED', 'REJECTED', 'CANCELED'],
  EXECUTED: [],
  REJECTED: [],
  CANCELED: [],
};

export const STATUS_LABEL: Record<TransferStatus, string> = {
  PENDING: 'En attente', EXECUTED: 'Exécuté', REJECTED: 'Rejeté', CANCELED: 'Annulé',
};
export const ACTION_LABEL: Record<TransferStatus, string> = {
  PENDING: '', EXECUTED: 'Exécuter', REJECTED: 'Rejeter', CANCELED: 'Annuler',
};
