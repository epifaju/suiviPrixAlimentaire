export interface VariantDto {
  label: string;
  unit: string;
  conversionFactor: number;
}

export interface CategoryOption {
  value: string;
  labelFr: string;
  labelPt: string;
}

export interface ProductResponse {
  id: number;
  name: string;
  namePt?: string | null;
  category: string;
  categoryPt?: string | null;
  defaultUnit: string;
  variants: VariantDto[];
  description?: string | null;
  descriptionPt?: string | null;
  /** URL relative, ex. `/uploads/products/...`, ou null si aucune image. */
  imageUrl?: string | null;
  isActive: boolean;
  createdAt: string;
}

export interface ProductRequest {
  name: string;
  namePt?: string;
  category: string;
  categoryPt?: string;
  defaultUnit: string;
  description?: string;
  descriptionPt?: string;
  /** URL relative `/uploads/products/...`, ou null pour retirer l'image. */
  imageUrl?: string | null;
  variants?: VariantDto[];
  isActive?: boolean;
}

export interface ProductFilters {
  category?: string;
  search?: string;
  active?: boolean;
  page?: number;
  size?: number;
  sort?: string;
}
