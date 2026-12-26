import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { modelingApi } from '../api/modeling';
import { collaborationApi } from '../api/collaboration';
import type { ElementKind, Workshop } from '../api/types';
import { useToast } from '../ui/Toasts';
import type { Point } from './grammar';

const POLL_MS = 3000;

/** Lecture et modification du board. L'affichage est mis à jour tout de suite, puis confirmé par le serveur. */
export function useBoard(workshopId: string) {
  const queryClient = useQueryClient();
  const toast = useToast();
  const workshopKey = ['workshop', workshopId];
  const timelineKey = ['timeline', workshopId];

  const workshop = useQuery({
    queryKey: workshopKey,
    queryFn: () => modelingApi.getWorkshop(workshopId),
    refetchInterval: POLL_MS,
  });
  const timeline = useQuery({
    queryKey: timelineKey,
    queryFn: () => collaborationApi.getTimeline(workshopId),
    refetchInterval: POLL_MS,
  });

  async function changeLocally(change: (current: Workshop) => Workshop) {
    // Une lecture partie avant la modification écraserait l'affichage avec l'ancien état.
    await queryClient.cancelQueries({ queryKey: workshopKey });
    queryClient.setQueryData<Workshop>(workshopKey, (current) => current && change(current));
  }

  const settle = {
    onError: (error: Error) => toast(error.message, 'error'),
    onSettled: () => {
      // Kafka livre l'historique et la validation une fraction de seconde plus tard.
      setTimeout(() => void queryClient.invalidateQueries({ queryKey: timelineKey }), 800);
      return queryClient.invalidateQueries({ queryKey: workshopKey });
    },
  };

  const addElement = useMutation({
    mutationFn: ({ kind, label, position }: { kind: ElementKind; label: string; position: Point }) =>
      modelingApi.addElement(workshopId, kind, label, position),
    onSuccess: (element) =>
      changeLocally((current) => ({ ...current, elements: [...current.elements, element] })),
    ...settle,
  });

  const updateElement = useMutation({
    mutationFn: ({ id, ...change }: { id: string; label?: string; x?: number; y?: number }) =>
      modelingApi.updateElement(workshopId, id, change),
    onMutate: ({ id, ...change }) =>
      changeLocally((current) => ({
        ...current,
        elements: current.elements.map((element) => (element.id === id ? { ...element, ...change } : element)),
      })),
    ...settle,
  });

  const addLink = useMutation({
    mutationFn: ({ sourceId, targetId }: { sourceId: string; targetId: string }) =>
      modelingApi.addLink(workshopId, sourceId, targetId),
    onSuccess: (link) => changeLocally((current) => ({ ...current, links: [...current.links, link] })),
    ...settle,
  });

  const remove = useMutation({
    mutationFn: async ({ elementIds, linkIds }: { elementIds: string[]; linkIds: string[] }) => {
      for (const id of linkIds) await modelingApi.removeLink(workshopId, id);
      for (const id of elementIds) await modelingApi.removeElement(workshopId, id);
    },
    onMutate: ({ elementIds, linkIds }) =>
      changeLocally((current) => ({
        ...current,
        elements: current.elements.filter((element) => !elementIds.includes(element.id)),
        links: current.links.filter(
          (link) =>
            !linkIds.includes(link.id) && !elementIds.includes(link.sourceId) && !elementIds.includes(link.targetId),
        ),
      })),
    ...settle,
  });

  return { workshop, timeline, addElement, updateElement, addLink, remove };
}

export type BoardActions = Pick<ReturnType<typeof useBoard>, 'addElement' | 'updateElement' | 'addLink' | 'remove'>;
