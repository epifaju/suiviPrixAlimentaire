import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { BasketItem } from '@/types/basket';

interface BasketState {
  items: BasketItem[];
  cityId: number | null;
  addItem: (item: BasketItem) => void;
  removeItem: (productId: number) => void;
  updateQuantity: (productId: number, quantity: number) => void;
  clearBasket: () => void;
  setCityId: (cityId: number | null) => void;
}

export const useBasketStore = create<BasketState>()(
  persist(
    (set, get) => ({
      items: [],
      cityId: null,

      addItem: (item) => {
        const existing = get().items.find((i) => i.productId === item.productId);
        if (existing) {
          set({
            items: get().items.map((i) =>
              i.productId === item.productId
                ? { ...i, quantity: i.quantity + item.quantity }
                : i,
            ),
          });
        } else {
          set({ items: [...get().items, item] });
        }
      },

      removeItem: (productId) =>
        set({ items: get().items.filter((i) => i.productId !== productId) }),

      updateQuantity: (productId, quantity) =>
        set({
          items: get().items.map((i) =>
            i.productId === productId ? { ...i, quantity: Math.max(0.1, quantity) } : i,
          ),
        }),

      clearBasket: () => set({ items: [] }),

      setCityId: (cityId) => set({ cityId }),
    }),
    { name: 'foodprice-basket' },
  ),
);
