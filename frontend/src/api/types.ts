export type ElementKind = 'ACTOR' | 'SYSTEM' | 'EVENT' | 'COMMAND' | 'AGGREGATE' | 'POLICY' | 'READ_MODEL';

export interface User {
  id: string;
  name: string;
  email: string;
}

export interface Session {
  token: string;
  expiresAt: string;
  user: User;
}

export interface WorkshopSummary {
  id: string;
  name: string;
  description: string;
  ownerId: string;
  createdAt: string;
  elementCount: number;
  memberCount: number;
}

export interface BoardElement {
  id: string;
  kind: ElementKind;
  label: string;
  x: number;
  y: number;
}

export interface BoardLink {
  id: string;
  sourceId: string;
  targetId: string;
}

export interface Member extends User {
  owner: boolean;
}

export interface Workshop {
  id: string;
  name: string;
  description: string;
  createdAt: string;
  members: Member[];
  elements: BoardElement[];
  links: BoardLink[];
}

export type ValidationStatus = 'OK' | 'MISSING_COMMAND' | 'MISSING_AGGREGATE' | 'MISSING_ACTOR' | 'MISSING_EVENT';

export interface Issue {
  code: ValidationStatus;
  elementId: string;
  elementLabel: string;
  message: string;
}

export interface Activity {
  id: string;
  type: string;
  userId: string;
  userName: string;
  summary: string;
  occurredAt: string;
}

export interface Timeline {
  validation: { status: ValidationStatus; issues: Issue[]; validatedAt: string };
  activities: Activity[];
}

export type ExportFormat = 'JSON' | 'PLANTUML';

export interface ExportDocument {
  id: string;
  format: ExportFormat;
  fileName: string;
  requestedAt: string;
  completedAt: string;
}

export interface Notification {
  id: string;
  workshopId: string;
  workshopName: string;
  message: string;
  createdAt: string;
  read: boolean;
}
