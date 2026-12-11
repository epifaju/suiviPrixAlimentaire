import { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useUploadPricePhoto } from '@/api/useUpload';
import { Button } from '@/components/ui/Button';

interface PhotoUploadFieldProps {
  value?: string | null;
  onChange: (url: string | undefined) => void;
  disabled?: boolean;
}

export function PhotoUploadField({ value, onChange, disabled }: PhotoUploadFieldProps) {
  const { t } = useTranslation('step10');
  const inputRef = useRef<HTMLInputElement>(null);
  const upload = useUploadPricePhoto();
  const [preview, setPreview] = useState<string | null>(null);

  const displayUrl = preview ?? value ?? null;

  const onFile = async (file: File | undefined) => {
    if (!file) return;
    setPreview(URL.createObjectURL(file));
    try {
      const { url } = await upload.mutateAsync(file);
      onChange(url);
    } catch {
      setPreview(null);
      onChange(undefined);
    }
  };

  return (
    <div className="grid gap-2 md:col-span-2">
      <label className="text-sm font-medium text-slate-700">{t('upload.photo_label')}</label>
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
          onClick={() => inputRef.current?.click()}
        >
          {t('upload.choose')}
        </Button>
        {displayUrl && (
          <Button
            type="button"
            size="sm"
            variant="ghost"
            disabled={disabled}
            onClick={() => {
              setPreview(null);
              onChange(undefined);
              if (inputRef.current) inputRef.current.value = '';
            }}
          >
            {t('upload.remove')}
          </Button>
        )}
      </div>
      {displayUrl && (
        <img
          src={displayUrl}
          alt=""
          className="max-h-40 rounded border object-contain"
        />
      )}
    </div>
  );
}
