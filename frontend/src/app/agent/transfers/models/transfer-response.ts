export interface TransferResponse {
  id: number;
  payoutCode: string;

  sentAmount: number;
  receivedAmount: number;
  cost: number;

  sendingCurrency: string;
  receivedCurrency: string;

  status: 'PENDING' | 'PAID' | 'CANCELED';
  payoutMethod: 'CASH' | 'MOBILE_MONEY';

  createdAt: string;
  expiredAt: string;

  senderName: string;
  beneficiaryName: string;
  agentName: string;
}