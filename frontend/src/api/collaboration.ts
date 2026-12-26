import { http } from './http';
import type { ExportDocument, Notification, Timeline } from './types';

/** Collaboration & Notification Service */
export const collaborationApi = {
  getTimeline: (workshopId: string) => http.get<Timeline>(`/api/activities?workshopId=${workshopId}`),
  listExports: (workshopId: string) => http.get<ExportDocument[]>(`/api/exports?workshopId=${workshopId}`),
  downloadExport: (id: string) => http.blob(`/api/exports/${id}/content`),
  listNotifications: () => http.get<Notification[]>('/api/notifications'),
  markAllRead: () => http.postVoid('/api/notifications/read-all'),
};
