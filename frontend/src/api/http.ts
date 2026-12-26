import { clearSession, loadSession } from '../auth/session';

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
  ) {
    super(message);
  }
}

async function send(method: string, path: string, body?: unknown): Promise<Response> {
  const headers: Record<string, string> = {};
  const session = loadSession();
  if (session) headers.Authorization = `Bearer ${session.token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  let response: Response;
  try {
    response = await fetch(path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
  } catch {
    throw new ApiError(0, 'Serveur injoignable. Vérifiez votre connexion, puis réessayez.');
  }
  if (response.ok) return response;

  if (response.status === 401 && session) {
    clearSession();
    throw new ApiError(401, 'Votre session a expiré. Reconnectez-vous.');
  }
  throw new ApiError(response.status, await errorMessage(response));
}

/** Les services répondent avec un « problem detail » dont le champ detail est lisible par l'utilisateur. */
async function errorMessage(response: Response): Promise<string> {
  try {
    const problem = (await response.json()) as { detail?: string };
    if (problem.detail) return problem.detail;
  } catch {
    // réponse sans JSON : message générique ci-dessous
  }
  return `Le serveur a répondu avec une erreur (${response.status}). Réessayez dans un instant.`;
}

async function sendJson<T>(method: string, path: string, body?: unknown): Promise<T> {
  return (await (await send(method, path, body)).json()) as T;
}

async function sendVoid(method: string, path: string, body?: unknown): Promise<void> {
  await send(method, path, body);
}

export const http = {
  get: <T>(path: string) => sendJson<T>('GET', path),
  post: <T>(path: string, body: unknown) => sendJson<T>('POST', path, body),
  patch: <T>(path: string, body: unknown) => sendJson<T>('PATCH', path, body),
  postVoid: (path: string, body?: unknown) => sendVoid('POST', path, body),
  delete: (path: string) => sendVoid('DELETE', path),
  blob: async (path: string) => (await send('GET', path)).blob(),
};
