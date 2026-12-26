import { ReactFlowProvider } from '@xyflow/react';
import { useState } from 'react';
import { Link, useParams } from 'react-router';
import type { Issue } from '../api/types';
import { Board } from '../board/Board';
import { STATUS_TEXT } from '../board/grammar';
import { SidePanel } from '../board/SidePanel';
import { useBoard } from '../board/useBoard';
import { TopBar } from '../ui/TopBar';

const NO_ISSUES: Issue[] = [];

export function BoardPage() {
  const { workshopId } = useParams();
  // La clé remet le board à zéro quand on passe d'un workshop à un autre.
  return <LoadedBoard key={workshopId} workshopId={workshopId!} />;
}

function LoadedBoard({ workshopId }: { workshopId: string }) {
  const { workshop, timeline, ...actions } = useBoard(workshopId);
  const [focusRequest, setFocusRequest] = useState<{ elementId: string } | null>(null);
  const status = timeline.data?.validation.status;

  if (!workshop.data) {
    return (
      <>
        <TopBar />
        <main className="page-message">
          {workshop.error ? (
            <>
              <h1>Ce workshop ne s'ouvre pas</h1>
              <p>{workshop.error.message}</p>
              <Link to="/">Revenir à mes workshops</Link>
            </>
          ) : (
            <p>Chargement du board…</p>
          )}
        </main>
      </>
    );
  }

  return (
    <div className="board-page">
      <TopBar>
        <h1>{workshop.data.name}</h1>
        {status && workshop.data.elements.length > 0 && (
          <span className={`status ${status === 'OK' ? 'status-ok' : 'status-todo'}`} role="status">
            {STATUS_TEXT[status]}
          </span>
        )}
        {workshop.error && <span className="status status-todo">Connexion perdue, nouvelle tentative…</span>}
      </TopBar>
      <main className="board-layout">
        <ReactFlowProvider>
          <Board
            workshop={workshop.data}
            issues={timeline.data?.validation.issues ?? NO_ISSUES}
            actions={actions}
            focusRequest={focusRequest}
          />
        </ReactFlowProvider>
        <SidePanel
          workshop={workshop.data}
          timeline={timeline.data}
          timelineError={timeline.error}
          onFocusElement={(elementId) => setFocusRequest({ elementId })}
        />
      </main>
    </div>
  );
}
