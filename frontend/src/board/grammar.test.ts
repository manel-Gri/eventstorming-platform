import { describe, expect, it } from 'vitest';
import { canLink, freeSpot } from './grammar';

describe('canLink', () => {
  it('accepte le parcours complet', () => {
    expect(canLink('ACTOR', 'COMMAND')).toBe(true);
    expect(canLink('COMMAND', 'AGGREGATE')).toBe(true);
    expect(canLink('AGGREGATE', 'EVENT')).toBe(true);
    expect(canLink('EVENT', 'POLICY')).toBe(true);
    expect(canLink('POLICY', 'COMMAND')).toBe(true);
  });

  it('refuse les raccourcis et le sens inverse', () => {
    expect(canLink('ACTOR', 'EVENT')).toBe(false);
    expect(canLink('EVENT', 'COMMAND')).toBe(false);
    expect(canLink('EVENT', 'EVENT')).toBe(false);
  });
});

describe('freeSpot', () => {
  it('garde la position quand elle est libre', () => {
    expect(freeSpot({ x: 10, y: 10 }, [{ x: 200, y: 10 }])).toEqual({ x: 10, y: 10 });
  });

  it('décale tant que la place est prise', () => {
    expect(freeSpot({ x: 0, y: 0 }, [{ x: 0, y: 0 }, { x: 20, y: 136 }])).toEqual({ x: 0, y: 272 });
  });
});
