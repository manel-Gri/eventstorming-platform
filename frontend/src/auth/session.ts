import { useSyncExternalStore } from 'react';
import type { Session } from '../api/types';

const KEY = 'eventstorming.session';
const listeners = new Set<() => void>();
let current: Session | null = read();

function read(): Session | null {
  try {
    const stored = localStorage.getItem(KEY);
    const session = stored ? (JSON.parse(stored) as Session) : null;
    return session && new Date(session.expiresAt) > new Date() ? session : null;
  } catch {
    return null;
  }
}

function update(session: Session | null) {
  current = session;
  try {
    if (session) localStorage.setItem(KEY, JSON.stringify(session));
    else localStorage.removeItem(KEY);
  } catch {
    // stockage indisponible : la session reste valable jusqu'au rechargement de la page
  }
  listeners.forEach((listener) => listener());
}

export const loadSession = () => current;
export const saveSession = (session: Session) => update(session);
export const clearSession = () => update(null);

export function useSession(): Session | null {
  return useSyncExternalStore((listener) => {
    listeners.add(listener);
    return () => listeners.delete(listener);
  }, loadSession);
}
