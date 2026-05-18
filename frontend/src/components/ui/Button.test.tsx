import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { Button } from './Button';

describe('Button', () => {
  it('renders children', () => {
    render(<Button>Enregistrer</Button>);
    expect(screen.getByRole('button', { name: 'Enregistrer' })).toBeInTheDocument();
  });

  it('is disabled when loading', () => {
    render(<Button loading>Chargement</Button>);
    expect(screen.getByRole('button')).toBeDisabled();
  });
});
