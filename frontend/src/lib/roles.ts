import type { UserRole } from '@/types/common';
import { ROLE_HIERARCHY } from './constants';

export function hasMinRole(userRole: UserRole | undefined, required: UserRole): boolean {
  if (!userRole) return false;
  const userIndex = ROLE_HIERARCHY.indexOf(userRole);
  const requiredIndex = ROLE_HIERARCHY.indexOf(required);
  if (userIndex < 0 || requiredIndex < 0) return false;
  return userIndex >= requiredIndex;
}

export function hasAnyRole(userRole: UserRole | undefined, roles: UserRole[]): boolean {
  return roles.some((role) => hasMinRole(userRole, role));
}
