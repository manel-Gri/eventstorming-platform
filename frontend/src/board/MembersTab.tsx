import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { modelingApi } from '../api/modeling';
import type { Workshop } from '../api/types';
import { useToast } from '../ui/Toasts';

export function MembersTab({ workshop }: { workshop: Workshop }) {
  const [email, setEmail] = useState('');
  const [message, setMessage] = useState('');
  const queryClient = useQueryClient();
  const toast = useToast();
  const onError = (error: Error) => toast(error.message, 'error');

  const invite = useMutation({
    mutationFn: () => modelingApi.addMember(workshop.id, email),
    onSuccess: (updated) => {
      queryClient.setQueryData(['workshop', workshop.id], updated);
      setEmail('');
      toast('Membre ajouté.');
    },
    onError,
  });
  const notify = useMutation({
    mutationFn: () => modelingApi.notifyMembers(workshop.id, message),
    onSuccess: () => {
      setMessage('');
      toast('Message envoyé.');
    },
    onError,
  });

  const submit = (action: () => void) => (event: FormEvent) => {
    event.preventDefault();
    action();
  };

  return (
    <>
      <ul className="rows">
        {workshop.members.map((member) => (
          <li key={member.id}>
            <span>
              {member.name} <small>{member.email}</small>
            </span>
            {member.owner && <small>Créateur</small>}
          </li>
        ))}
      </ul>
      <form onSubmit={submit(() => invite.mutate())}>
        <label>
          Ajouter un membre
          <input
            type="email"
            required
            placeholder="Email de son compte"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
          />
        </label>
        <button disabled={invite.isPending}>Ajouter</button>
      </form>
      {workshop.members.length > 1 && (
        <form onSubmit={submit(() => notify.mutate())}>
          <label>
            Prévenir les autres membres
            <textarea
              required
              rows={3}
              maxLength={500}
              value={message}
              onChange={(event) => setMessage(event.target.value)}
            />
          </label>
          <button disabled={notify.isPending}>Envoyer</button>
        </form>
      )}
    </>
  );
}
