import { useMutation } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { modelingApi } from '../api/modeling';
import type { ElementKind } from '../api/types';
import { saveSession } from '../auth/session';
import { KINDS } from '../board/grammar';

const EXAMPLE: [ElementKind, string][] = [
  ['ACTOR', 'Customer'],
  ['COMMAND', 'PlaceOrder'],
  ['AGGREGATE', 'Order'],
  ['EVENT', 'OrderPlaced'],
];

export function AuthPage() {
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const registering = mode === 'register';
  const authenticate = useMutation({
    mutationFn: (form: FormData) => {
      const field = (name: string) => String(form.get(name) ?? '');
      return registering
        ? modelingApi.register(field('name'), field('email'), field('password'))
        : modelingApi.login(field('email'), field('password'));
    },
    onSuccess: saveSession,
  });

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    authenticate.mutate(new FormData(event.currentTarget));
  }

  function switchMode() {
    authenticate.reset();
    setMode(registering ? 'login' : 'register');
  }

  return (
    <main className="auth">
      <section className="auth-wall">
        <h1>Racontez votre métier, une note après l'autre</h1>
        <p>
          Posez les événements, trouvez ce qui les déclenche, et voyez aussitôt ce qui manque à votre modèle.
        </p>
        <ol className="example" aria-label="Exemple de parcours">
          {EXAMPLE.map(([kind, label]) => (
            <li key={kind} className={`note note-${kind}`}>
              <span className="note-label">{label}</span>
              <span className="note-kind">{KINDS[kind].name}</span>
            </li>
          ))}
        </ol>
      </section>
      <section className="auth-form">
        <form onSubmit={submit}>
          <h2>{registering ? 'Créer un compte' : 'Se connecter'}</h2>
          {registering && (
            <label>
              Nom
              <input name="name" required maxLength={120} autoComplete="name" />
            </label>
          )}
          <label>
            Email
            <input name="email" type="email" required autoComplete="email" />
          </label>
          <label>
            Mot de passe
            <input
              name="password"
              type="password"
              required
              minLength={registering ? 8 : undefined}
              maxLength={72}
              autoComplete={registering ? 'new-password' : 'current-password'}
            />
            {registering && <small>8 caractères au minimum</small>}
          </label>
          {authenticate.error && (
            <p className="form-error" role="alert">
              {authenticate.error.message}
            </p>
          )}
          <button disabled={authenticate.isPending}>{registering ? 'Créer mon compte' : 'Se connecter'}</button>
          <button type="button" className="text-button" onClick={switchMode}>
            {registering ? "J'ai déjà un compte" : 'Créer un compte'}
          </button>
        </form>
      </section>
    </main>
  );
}
