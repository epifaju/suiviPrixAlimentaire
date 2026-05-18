export interface BasketItem {
  productId: number;
  productName: string;
  quantity: number;
  unit: string;
  category?: string;
}

export interface BasketState {
  items: BasketItem[];
  cityId: number | null;
}
