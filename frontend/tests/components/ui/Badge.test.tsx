import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { Badge } from '@/components/ui/Badge';

describe('Badge', () => {
  it('affiche le libellé avec la variante success', () => {
    render(<Badge variant="success">Meilleur prix</Badge>);
    expect(screen.getByText('Meilleur prix')).toHaveClass('bg-green-100');
  });
});
