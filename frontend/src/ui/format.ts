const relative = new Intl.RelativeTimeFormat('fr', { numeric: 'auto' });
const date = new Intl.DateTimeFormat('fr', { day: 'numeric', month: 'long', year: 'numeric' });

export function timeAgo(iso: string, now = Date.now()): string {
  const seconds = Math.min(0, Math.round((new Date(iso).getTime() - now) / 1000));
  if (seconds > -10) return "à l'instant";
  if (seconds > -60) return relative.format(seconds, 'second');
  if (seconds > -3600) return relative.format(Math.round(seconds / 60), 'minute');
  if (seconds > -86400) return relative.format(Math.round(seconds / 3600), 'hour');
  return relative.format(Math.round(seconds / 86400), 'day');
}

export const longDate = (iso: string) => date.format(new Date(iso));

/** Évite qu'un guillemet français se retrouve seul en début ou en fin de ligne. */
export const keepQuotes = (text: string) => text.replaceAll('« ', '«\u00a0').replaceAll(' »', '\u00a0»');
