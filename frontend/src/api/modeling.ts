import { http } from './http';
import type { BoardElement, BoardLink, ElementKind, ExportFormat, Session, Workshop, WorkshopSummary } from './types';

/** Workspace & Modeling Service */
export const modelingApi = {
  register: (name: string, email: string, password: string) =>
    http.post<Session>('/api/auth/register', { name, email, password }),
  login: (email: string, password: string) => http.post<Session>('/api/auth/login', { email, password }),

  listWorkshops: () => http.get<WorkshopSummary[]>('/api/workshops'),
  createWorkshop: (name: string, description: string) =>
    http.post<Workshop>('/api/workshops', { name, description }),
  getWorkshop: (id: string) => http.get<Workshop>(`/api/workshops/${id}`),
  addMember: (id: string, email: string) => http.post<Workshop>(`/api/workshops/${id}/members`, { email }),

  addElement: (id: string, kind: ElementKind, label: string, position: { x: number; y: number }) => {
    if (kind === 'ACTOR') {
      return http.post<BoardElement>(`/api/workshops/${id}/actors`, { name: label, ...position });
    }
    if (kind === 'SYSTEM') {
      return http.post<BoardElement>(`/api/workshops/${id}/systems`, { name: label, ...position });
    }
    return http.post<BoardElement>(`/api/workshops/${id}/notes`, { type: kind, label, ...position });
  },
  updateElement: (id: string, elementId: string, change: { label?: string; x?: number; y?: number }) =>
    http.patch<BoardElement>(`/api/workshops/${id}/elements/${elementId}`, change),
  removeElement: (id: string, elementId: string) => http.delete(`/api/workshops/${id}/elements/${elementId}`),

  addLink: (id: string, sourceId: string, targetId: string) =>
    http.post<BoardLink>(`/api/workshops/${id}/links`, { sourceId, targetId }),
  removeLink: (id: string, linkId: string) => http.delete(`/api/workshops/${id}/links/${linkId}`),

  requestExport: (id: string, format: ExportFormat) =>
    http.post<{ jobId: string }>(`/api/workshops/${id}/export`, { format }),
  notifyMembers: (id: string, message: string) => http.postVoid(`/api/workshops/${id}/notifications`, { message }),
};
