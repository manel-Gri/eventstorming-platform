import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import type { FormEvent } from 'react';
import { Link, useNavigate } from 'react-router';
import { modelingApi } from '../api/modeling';
import { longDate } from '../ui/format';
import { useToast } from '../ui/Toasts';
import { TopBar } from '../ui/TopBar';

const plural = (count: number, word: string) => `${count} ${word}${count > 1 ? 's' : ''}`;

export function WorkshopsPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const toast = useToast();
  const { data: workshops, error } = useQuery({ queryKey: ['workshops'], queryFn: modelingApi.listWorkshops });
  const create = useMutation({
    mutationFn: ({ name, description }: { name: string; description: string }) =>
      modelingApi.createWorkshop(name, description),
    onSuccess: (workshop) => {
      queryClient.setQueryData(['workshop', workshop.id], workshop);
      void navigate(`/workshops/${workshop.id}`);
    },
    onError: (failure) => toast(failure.message, 'error'),
  });

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    create.mutate({ name: String(form.get('name')), description: String(form.get('description')) });
  }

  return (
    <>
      <TopBar />
      <main className="workshops">
        <section>
          <h1>Mes workshops</h1>
          {error && <p className="form-error">{error.message}</p>}
          {workshops?.length === 0 && (
            <p className="hint">Aucun workshop pour l'instant. Donnez un nom au premier et le board s'ouvrira.</p>
          )}
          <ul className="workshop-list">
            {workshops?.map((workshop) => (
              <li key={workshop.id}>
                <Link to={`/workshops/${workshop.id}`}>
                  <strong>{workshop.name}</strong>
                  {workshop.description && <span>{workshop.description}</span>}
                  <small>
                    {plural(workshop.elementCount, 'élément')}, {plural(workshop.memberCount, 'membre')}, créé le{' '}
                    {longDate(workshop.createdAt)}
                  </small>
                </Link>
              </li>
            ))}
          </ul>
        </section>
        <form onSubmit={submit} className="new-workshop">
          <h2>Nouveau workshop</h2>
          <label>
            Nom
            <input name="name" required maxLength={120} placeholder="E-Commerce EventStorming" />
          </label>
          <label>
            Sujet (facultatif)
            <textarea name="description" rows={3} maxLength={500} />
          </label>
          <button disabled={create.isPending}>Créer le workshop</button>
        </form>
      </main>
    </>
  );
}
