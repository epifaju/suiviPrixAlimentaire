export interface PushSubscriptionRequest {
  endpoint: string;
  p256dhKey: string;
  authKey: string;
  userAgent?: string;
}

export interface VapidPublicKeyResponse {
  publicKey: string;
}
