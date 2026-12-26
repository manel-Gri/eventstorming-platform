import type { ReactNode } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router';
import { clearSession, useSession } from '../auth/session';
import { Notifications } from './Notifications';

export function TopBar({ children }: { children?: ReactNode }) {
  const session = useSession();
  const queryClient = useQueryClient();

  function logout() {
    clearSession();
    queryClient.clear(); // les données de ce compte ne doivent pas rester pour le suivant
  }

  return (
    <header className="topbar">
      <Link to="/" className="brand" aria-label="EventStorming, mes workshops">
        <img src="/favicon.svg" alt="" width="26" height="26" />
        <span>EventStorming</span>
      </Link>
      <div className="topbar-content">{children}</div>
      <Notifications />
      <span className="user-name">{session?.user.name}</span>
      <button type="button" className="quiet" onClick={logout}>
        Se déconnecter
      </button>
    </header>
  );
}
