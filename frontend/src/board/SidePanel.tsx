import { useState } from 'react';
import type { Timeline, Workshop } from '../api/types';
import { keepQuotes, timeAgo } from '../ui/format';
import { ExportsTab } from './ExportsTab';
import { STATUS_TEXT } from './grammar';
import { MembersTab } from './MembersTab';

const TABS = ['Validation', 'Historique', 'Exports', 'Membres'] as const;
type Tab = (typeof TABS)[number];

interface Props {
  workshop: Workshop;
  timeline: Timeline | undefined;
  timelineError: Error | null;
  onFocusElement: (elementId: string) => void;
}

export function SidePanel({ workshop, timeline, timelineError, onFocusElement }: Props) {
  const [tab, setTab] = useState<Tab>('Validation');

  return (
    <aside className="side-panel" aria-label="Suivi du workshop">
      <nav className="tabs">
        {TABS.map((name) => (
          <button key={name} type="button" aria-pressed={tab === name} onClick={() => setTab(name)}>
            {name}
          </button>
        ))}
      </nav>
      <div className="tab-content">
        {(tab === 'Validation' || tab === 'Historique') && !timeline && (
          <p className="hint">{timelineError ? timelineError.message : 'Chargement…'}</p>
        )}
        {tab === 'Validation' && timeline && (
          <ValidationTab timeline={timeline} isEmpty={workshop.elements.length === 0} onFocus={onFocusElement} />
        )}
        {tab === 'Historique' && timeline && (
          <ol className="history">
            {timeline.activities.map((activity) => (
              <li key={activity.id}>
                <span>
                  <strong>{activity.userName}</strong> {keepQuotes(activity.summary)}
                </span>
                <time dateTime={activity.occurredAt}>{timeAgo(activity.occurredAt)}</time>
              </li>
            ))}
          </ol>
        )}
        {tab === 'Exports' && <ExportsTab workshopId={workshop.id} />}
        {tab === 'Membres' && <MembersTab workshop={workshop} />}
      </div>
    </aside>
  );
}

function ValidationTab({
  timeline,
  isEmpty,
  onFocus,
}: {
  timeline: Timeline;
  isEmpty: boolean;
  onFocus: (elementId: string) => void;
}) {
  const { status, issues } = timeline.validation;
  if (status === 'OK') {
    return (
      <p className="hint">
        {isEmpty
          ? 'Les règles de l’Event Storming sont vérifiées à chaque modification du board.'
          : 'Chaque Event a sa Command et son Aggregate, chaque Command est déclenchée par quelqu’un.'}
      </p>
    );
  }
  return (
    <ul className="issues">
      {issues.map((issue) => (
        <li key={issue.code + issue.elementId}>
          <button type="button" onClick={() => onFocus(issue.elementId)}>
            <strong>{STATUS_TEXT[issue.code]}</strong>
            {keepQuotes(issue.message)}
          </button>
        </li>
      ))}
    </ul>
  );
}
