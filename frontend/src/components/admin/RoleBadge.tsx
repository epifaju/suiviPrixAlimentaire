import { Badge } from '@/components/ui/Badge';
import type { UserRole } from '@/types/common';

const roleVariant: Record<UserRole, 'danger' | 'warning' | 'info' | 'success' | 'neutral'> = {
  ADMIN: 'danger',
  VALIDATOR: 'warning',
  COLLECTOR: 'info',
  ANALYST: 'success',
  USER: 'neutral',
  VISITOR: 'neutral',
};

export function RoleBadge({ role }: { role: UserRole }) {
  return <Badge variant={roleVariant[role] ?? 'neutral'}>{role}</Badge>;
}
