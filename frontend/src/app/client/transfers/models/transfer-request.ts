export interface TransferRequest {
  sentAmount: number;
  sendingCurrencyId: number;
  receivedCurrencyId: number;
  senderId: number;
  beneficiaryId: number;
  pricingGridId: number;
  payoutMethod: 'CASH' | 'MOBILE_MONEY';
}