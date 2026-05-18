import type { BasketItem } from './basket';

export interface SavedBasketResponse {
  id: number;
  name: string;
  userId: number;
  items: BasketItem[];
  createdAt: string;
  updatedAt: string;
}

export interface BasketRequest {
  name: string;
  items: BasketItem[];
}
