import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router';
import { collaborationApi } from '../api/collaboration';
import { keepQuotes, timeAgo } from './format';

export function Notifications() {
  const [open, setOpen] = useState(false);
  const container = useRef<HTMLDivElement>(null);
  const queryClient = useQueryClient();
  const { data: notifications = [] } = useQuery({
    queryKey: ['notifications'],
    queryFn: collaborationApi.listNotifications,
    refetchInterval: 5000,
  });
  const markAllRead = useMutation({
    mutationFn: collaborationApi.markAllRead,
    onSettled: () => queryClient.invalidateQueries({ queryKey: ['notifications'] }),
  });
  const unread = notifications.filter((notification) => !notification.read).length;

  useEffect(() => {
    if (!open) return;
    const close = (event: Event) => {
      if (event instanceof KeyboardEvent ? event.key === 'Escape' : !container.current?.contains(event.target as Node)) {
        setOpen(false);
      }
    };
    document.addEventListener('pointerdown', close);
    document.addEventListener('keydown', close);
    return () => {
      document.removeEventListener('pointerdown', close);
      document.removeEventListener('keydown', close);
    };
  }, [open]);

  return (
    <div className="notifications" ref={container}>
      <button type="button" className="quiet" aria-expanded={open} onClick={() => setOpen(!open)}>
        Notifications
        {unread > 0 && (
          <span className="count">
            {unread}
            <span className="sr-only"> non lues</span>
          </span>
        )}
      </button>
      {open && (
        <div className="popover">
          {notifications.length === 0 ? (
            <p className="hint">Rien pour l'instant. Les invitations, messages et exports prêts arriveront ici.</p>
          ) : (
            <>
              {unread > 0 && (
                <button type="button" className="text-button" onClick={() => markAllRead.mutate()}>
                  Tout marquer comme lu
                </button>
              )}
              <ul>
                {notifications.map((notification) => (
                  <li key={notification.id} className={notification.read ? undefined : 'unread'}>
                    <Link to={`/workshops/${notification.workshopId}`} onClick={() => setOpen(false)}>
                      {keepQuotes(notification.message)}
                    </Link>
                    <small>
                      {notification.workshopName}, {timeAgo(notification.createdAt)}
                    </small>
                  </li>
                ))}
              </ul>
            </>
          )}
        </div>
      )}
    </div>
  );
}
