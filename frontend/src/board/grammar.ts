import type { ElementKind, ValidationStatus } from '../api/types';

export const KINDS: Record<ElementKind, { name: string; help: string }> = {
  EVENT: { name: 'Event', help: 'Un fait métier, au passé : OrderPlaced' },
  COMMAND: { name: 'Command', help: 'Une intention : PlaceOrder' },
  ACTOR: { name: 'Actor', help: 'La personne qui décide : Customer' },
  AGGREGATE: { name: 'Aggregate', help: 'L’objet qui applique les règles : Order' },
  POLICY: { name: 'Policy', help: 'Une réaction automatique à un Event' },
  READ_MODEL: { name: 'Read Model', help: 'L’information lue avant de décider' },
  SYSTEM: { name: 'Système externe', help: 'Un service tiers : Stripe' },
};

export const KIND_ORDER = Object.keys(KINDS) as ElementKind[];

/** Même grammaire que LinkRules dans le Modeling Service, qui reste l'autorité. */
const ALLOWED_TARGETS: Record<ElementKind, ElementKind[]> = {
  ACTOR: ['COMMAND'],
  COMMAND: ['AGGREGATE', 'SYSTEM', 'EVENT'],
  AGGREGATE: ['EVENT'],
  SYSTEM: ['EVENT'],
  EVENT: ['POLICY', 'READ_MODEL'],
  POLICY: ['COMMAND'],
  READ_MODEL: ['ACTOR'],
};

export const canLink = (source: ElementKind, target: ElementKind) => ALLOWED_TARGETS[source].includes(target);

export const STATUS_TEXT: Record<ValidationStatus, string> = {
  OK: 'Modèle valide',
  MISSING_COMMAND: 'Command manquante',
  MISSING_AGGREGATE: 'Aggregate manquant',
  MISSING_ACTOR: 'Actor manquant',
  MISSING_EVENT: 'Event manquant',
};

export interface Point {
  x: number;
  y: number;
}

/** Dimensions d'une note, identiques à celles de .note dans styles.css. */
export const NOTE_SIZE = { width: 148, height: 112 };

/** Descend la position souhaitée jusqu'à ne plus recouvrir une note existante. */
export function freeSpot(wanted: Point, taken: Point[]): Point {
  let spot = wanted;
  while (taken.some((point) => Math.abs(point.x - spot.x) < NOTE_SIZE.width && Math.abs(point.y - spot.y) < NOTE_SIZE.height)) {
    spot = { x: spot.x, y: spot.y + NOTE_SIZE.height + 24 };
  }
  return spot;
}
