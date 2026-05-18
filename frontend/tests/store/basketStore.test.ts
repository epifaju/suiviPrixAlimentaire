import { beforeEach, describe, expect, it } from 'vitest';
import { useBasketStore } from '@/store/basketStore';

describe('basketStore', () => {
  beforeEach(() => {
    useBasketStore.setState({ items: [], cityId: null });
  });

  it('fusionne la quantité si le produit existe déjà', () => {
    useBasketStore.getState().addItem({
      productId: 1,
      productName: 'Riz',
      quantity: 1,
      unit: 'kg',
    });
    useBasketStore.getState().addItem({
      productId: 1,
      productName: 'Riz',
      quantity: 2,
      unit: 'kg',
    });
    expect(useBasketStore.getState().items).toHaveLength(1);
    expect(useBasketStore.getState().items[0]?.quantity).toBe(3);
  });

  it('removeItem et setCityId', () => {
    useBasketStore.getState().addItem({
      productId: 1,
      productName: 'Riz',
      quantity: 1,
      unit: 'kg',
    });
    useBasketStore.getState().setCityId(2);
    useBasketStore.getState().removeItem(1);
    expect(useBasketStore.getState().items).toHaveLength(0);
    expect(useBasketStore.getState().cityId).toBe(2);
  });

  it('addItem, updateQuantity et clearBasket', () => {
    useBasketStore.getState().addItem({
      productId: 1,
      productName: 'Riz',
      quantity: 1,
      unit: 'kg',
    });
    useBasketStore.getState().addItem({
      productId: 2,
      productName: 'Tomate',
      quantity: 2,
      unit: 'kg',
    });
    expect(useBasketStore.getState().items).toHaveLength(2);

    useBasketStore.getState().updateQuantity(1, 3);
    expect(useBasketStore.getState().items.find((i) => i.productId === 1)?.quantity).toBe(3);

    useBasketStore.getState().clearBasket();
    expect(useBasketStore.getState().items).toHaveLength(0);
  });
});
