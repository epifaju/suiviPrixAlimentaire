import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { Input } from '@/components/ui/Input';

describe('Input', () => {
  it('associe label et champ', () => {
    render(<Input id="email" label="Email" value="" onChange={() => undefined} />);
    expect(screen.getByLabelText('Email')).toBeInTheDocument();
  });

  it('affiche le message d erreur', () => {
    render(<Input label="Prix" error="Requis" value="" onChange={() => undefined} />);
    expect(screen.getByText('Requis')).toBeInTheDocument();
  });
});
