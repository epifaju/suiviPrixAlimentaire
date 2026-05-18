export interface AlertNotificationResponse {
  id: number;
  alertId: number;
  productName: string;
  triggeredAt: string;
  priceValue: number;
  channel: string;
  sent: boolean;
}
