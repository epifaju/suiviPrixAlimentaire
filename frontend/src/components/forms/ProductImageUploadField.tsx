// ============================================================
// Fichier : frontend/src/components/forms/ProductImageUploadField.tsx
// Étape   : Admin produits – image catalogue
// Rôle    : Upload / preview / retrait de l'image produit (ADMIN)
// ============================================================

import { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useUploadProductImage } from '@/api/useUpload';
import { Button } from '@/components/ui/Button';

interface ProductImageUploadFieldProps {
  value?: string | null;
  onChange: (url: string | null) => void;
  disabled?: boolean;
}

export function ProductImageUploadField({
  value,
  onChange,
  disabled,
}: ProductImageUploadFieldProps) {
  const { t } = useTranslation('step10');
  const inputRef = useRef<HTMLInputElement>(null);
  const upload = useUploadProductImage();
  const [preview, setPreview] = useState<string | null>(null);

  const displayUrl = preview ?? value ?? null;

  const onFile = async (file: File | undefined) => {
    if (!file) return;
    const objectUrl = URL.createObjectURL(file);
    setPreview(objectUrl);
    try {
      const { url } = await upload.mutateAsync(file);
      onChange(url);
      setPreview(null);
      URL.revokeObjectURL(objectUrl);
    } catch {
      setPreview(null);
      URL.revokeObjectURL(objectUrl);
      onChange(null);
    }
  };

  const clear = () => {
    if (preview) {
      URL.revokeObjectURL(preview);
    }
    setPreview(null);
    onChange(null);
    if (inputRef.current) inputRef.current.value = '';
  };

  return (
    <div className="grid gap-2">
      <label className="text-sm font-medium text-slate-700">{t('products.image_label')}</label>
      <input
        ref={inputRef}
        type="file"
        accept="image/jpeg,image/png,image/webp"
        className="sr-only"
        disabled={disabled || upload.isPending}
        onChange={(e) => void onFile(e.target.files?.[0])}
      />
      <div className="flex flex-wrap items-center gap-2">
        <Button
          type="button"
          size="sm"
          variant="secondary"
          loading={upload.isPending}
          disabled={disabled}
          className="min-h-11 min-w-[44px]"
          onClick={() => inputRef.current?.click()}
        >
          {t('products.image_choose')}
        </Button>
        {displayUrl && (
          <Button
            type="button"
            size="sm"
            variant="ghost"
            disabled={disabled}
            className="min-h-11 min-w-[44px]"
            onClick={clear}
          >
            {t('products.image_remove')}
          </Button>
        )}
      </div>
      {displayUrl && (
        <img
          src={displayUrl}
          alt={t('products.image_alt')}
          className="max-h-40 w-auto max-w-full rounded border border-slate-200 object-contain"
        />
      )}
      {upload.isError && (
        <p className="text-sm text-red-600" role="alert">
          {t('products.image_error')}
        </p>
      )}
    </div>
  );
}
