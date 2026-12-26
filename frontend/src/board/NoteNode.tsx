import { Handle, Position, useConnection, type Node, type NodeProps } from '@xyflow/react';
import { Fragment, useRef } from 'react';
import type { ElementKind } from '../api/types';
import { canLink, KINDS } from './grammar';

export type NoteNodeType = Node<
  {
    kind: ElementKind;
    label: string;
    editing: boolean;
    problem?: string;
    onSubmit: (label: string) => void;
    onCancel: () => void;
  },
  'note'
>;

export function NoteNode({ id, data }: NodeProps<NoteNodeType>) {
  // Pendant qu'on tire un lien, les notes qui ne peuvent pas le recevoir s'effacent.
  const refused = useConnection<NoteNodeType, boolean>((connection) => {
    if (!connection.inProgress || connection.fromNode.id === id) return false;
    const from = connection.fromNode.data.kind;
    const pullingFromTarget = connection.fromHandle.type === 'target';
    return pullingFromTarget ? !canLink(data.kind, from) : !canLink(from, data.kind);
  });

  return (
    <div className={`note note-${data.kind}${refused ? ' note-refused' : ''}`} title={data.problem}>
      <Handle type="target" position={Position.Left} aria-label="Entrée du lien" />
      {data.editing ? (
        <LabelEditor initial={data.label} onSubmit={data.onSubmit} onCancel={data.onCancel} />
      ) : (
        <span className="note-label">{breakable(data.label)}</span>
      )}
      <span className="note-kind">{KINDS[data.kind].name}</span>
      {data.problem && (
        <span className="note-problem" role="img" aria-label={data.problem}>
          !
        </span>
      )}
      <Handle type="source" position={Position.Right} aria-label="Sortie du lien" />
    </div>
  );
}

/** Autorise le retour à la ligne entre les mots d'un nom comme « OrderPlaced ». */
function breakable(label: string) {
  return label.split(/(?<=\p{Ll})(?=\p{Lu})/u).map((word, index) => (
    <Fragment key={index}>
      {index > 0 && <wbr />}
      {word}
    </Fragment>
  ));
}

function LabelEditor({
  initial,
  onSubmit,
  onCancel,
}: {
  initial: string;
  onSubmit: (label: string) => void;
  onCancel: () => void;
}) {
  const done = useRef(false); // Entrée et Échap provoquent aussi un blur : on ne termine qu'une fois

  function finish(value: string | null) {
    if (done.current) return;
    done.current = true;
    const label = value?.trim();
    if (label && label !== initial) onSubmit(label);
    else onCancel();
  }

  return (
    <textarea
      className="note-editor nodrag nopan nowheel"
      aria-label="Texte de la note"
      defaultValue={initial}
      maxLength={120}
      placeholder="Écrivez, puis Entrée"
      ref={(element) => {
        if (element && document.activeElement !== element) {
          // React Flow place la note après le premier rendu : on attend l'image suivante
          requestAnimationFrame(() => {
            element.focus({ preventScroll: true });
            element.select();
          });
        }
      }}
      onKeyDown={(event) => {
        event.stopPropagation();
        if (event.key === 'Enter') {
          event.preventDefault();
          finish(event.currentTarget.value);
        }
        if (event.key === 'Escape') finish(null);
      }}
      onBlur={(event) => finish(event.currentTarget.value)}
    />
  );
}
