import {
  Background,
  BackgroundVariant,
  Controls,
  MarkerType,
  Panel,
  ReactFlow,
  useEdgesState,
  useNodesState,
  useReactFlow,
  type Connection,
  type Edge,
} from '@xyflow/react';
import { useCallback, useEffect, useRef, useState, type DragEvent } from 'react';
import type { ElementKind, Issue, Workshop } from '../api/types';
import { canLink, freeSpot, KINDS, KIND_ORDER, NOTE_SIZE, type Point } from './grammar';
import { NoteNode, type NoteNodeType } from './NoteNode';
import type { BoardActions } from './useBoard';

const nodeTypes = { note: NoteNode };
const DRAFT_ID = 'draft';
const DRAG_TYPE = 'application/x-eventstorming-kind';

interface Props {
  workshop: Workshop;
  issues: Issue[];
  actions: BoardActions;
  focusRequest: { elementId: string } | null;
}

export function Board({ workshop, issues, actions, focusRequest }: Props) {
  const { addElement, updateElement, addLink, remove } = actions;
  const [nodes, setNodes, onNodesChange] = useNodesState<NoteNodeType>([]);
  const [edges, setEdges, onEdgesChange] = useEdgesState<Edge>([]);
  const [draft, setDraft] = useState<{ kind: ElementKind; position: Point } | null>(null);
  const [editingId, setEditingId] = useState<string | null>(null);
  // Cadrage automatique à l'ouverture seulement : sur un board vide, il déplacerait la première note posée.
  const [fitOnOpen] = useState(workshop.elements.length > 0);
  const container = useRef<HTMLDivElement>(null);
  const flow = useReactFlow<NoteNodeType, Edge>();

  const addMutate = addElement.mutate;
  const updateMutate = updateElement.mutate;

  // Reporte l'état du serveur dans React Flow, sans perdre la sélection ni gêner un déplacement en cours.
  useEffect(() => {
    setNodes((current) => {
      const previous = new Map(current.map((node) => [node.id, node]));
      const fromServer = workshop.elements.map((element): NoteNodeType => {
        const known = previous.get(element.id);
        return {
          ...known,
          id: element.id,
          type: 'note',
          position: known?.dragging ? known.position : { x: element.x, y: element.y },
          data: {
            kind: element.kind,
            label: element.label,
            editing: editingId === element.id,
            problem: issues
              .filter((issue) => issue.elementId === element.id)
              .map((issue) => issue.message)
              .join('\n') || undefined,
            onSubmit: (label) => {
              setEditingId(null);
              updateMutate({ id: element.id, label });
            },
            onCancel: () => setEditingId(null),
          },
        };
      });
      if (!draft) return fromServer;
      return [
        ...fromServer,
        {
          ...previous.get(DRAFT_ID),
          id: DRAFT_ID,
          type: 'note',
          position: draft.position,
          draggable: false,
          connectable: false,
          selectable: false,
          deletable: false,
          data: {
            kind: draft.kind,
            label: '',
            editing: true,
            onSubmit: (label) => {
              addMutate({ kind: draft.kind, label, position: draft.position }, { onSettled: () => setDraft(null) });
            },
            onCancel: () => setDraft(null),
          },
        },
      ];
    });
  }, [workshop.elements, issues, draft, editingId, setNodes, addMutate, updateMutate]);

  useEffect(() => {
    setEdges((current) => {
      const selected = new Set(current.filter((edge) => edge.selected).map((edge) => edge.id));
      return workshop.links.map((link) => ({
        id: link.id,
        source: link.sourceId,
        target: link.targetId,
        selected: selected.has(link.id),
        markerEnd: { type: MarkerType.ArrowClosed, width: 18, height: 18, color: 'var(--ink)' },
      }));
    });
  }, [workshop.links, setEdges]);

  useEffect(() => {
    if (!focusRequest) return;
    const { elementId } = focusRequest;
    setNodes((current) => current.map((node) => ({ ...node, selected: node.id === elementId })));
    void flow.fitView({ nodes: [{ id: elementId }], maxZoom: 1.2, duration: 300 });
  }, [focusRequest, flow, setNodes]);

  function startDraft(kind: ElementKind, screen: Point) {
    const center = flow.screenToFlowPosition(screen);
    const wanted = {
      x: Math.round(center.x - NOTE_SIZE.width / 2),
      y: Math.round(center.y - NOTE_SIZE.height / 2),
    };
    setEditingId(null);
    setDraft({ kind, position: freeSpot(wanted, workshop.elements) });
  }

  function addAtCenter(kind: ElementKind) {
    const box = container.current!.getBoundingClientRect();
    startDraft(kind, { x: box.left + box.width / 2, y: box.top + box.height / 2 });
  }

  function onDrop(event: DragEvent) {
    const kind = event.dataTransfer.getData(DRAG_TYPE) as ElementKind | '';
    if (!kind) return;
    event.preventDefault();
    startDraft(kind, { x: event.clientX, y: event.clientY });
  }

  const isValidConnection = useCallback(
    ({ source, target }: Connection | Edge) => {
      const find = (id: string) => workshop.elements.find((element) => element.id === id);
      const from = find(source);
      const to = find(target);
      const exists = workshop.links.some((link) => link.sourceId === source && link.targetId === target);
      return !!from && !!to && !exists && canLink(from.kind, to.kind);
    },
    [workshop],
  );

  const selectedNodes = nodes.filter((node) => node.selected);
  const selectedEdges = edges.filter((edge) => edge.selected);
  const selectionSize = selectedNodes.length + selectedEdges.length;

  return (
    <div className="board">
      <div className="palette" role="toolbar" aria-label="Ajouter au board">
        {KIND_ORDER.map((kind) => (
          <button
            key={kind}
            type="button"
            className={`pad note-${kind}`}
            title={KINDS[kind].help}
            draggable
            onDragStart={(event) => {
              event.dataTransfer.setData(DRAG_TYPE, kind);
              event.dataTransfer.effectAllowed = 'copy';
            }}
            onClick={() => addAtCenter(kind)}
          >
            {KINDS[kind].name}
          </button>
        ))}
      </div>
      <div
        className="canvas"
        ref={container}
        onDrop={onDrop}
        onDragOver={(event) => {
          if (event.dataTransfer.types.includes(DRAG_TYPE)) event.preventDefault();
        }}
      >
        <ReactFlow
          nodes={nodes}
          edges={edges}
          nodeTypes={nodeTypes}
          onNodesChange={onNodesChange}
          onEdgesChange={onEdgesChange}
          onConnect={({ source, target }) => addLink.mutate({ sourceId: source, targetId: target })}
          isValidConnection={isValidConnection}
          onNodeDragStop={(_event, _node, moved) =>
            moved.forEach(({ id, position }) => {
              const saved = workshop.elements.find((element) => element.id === id);
              const x = Math.round(position.x);
              const y = Math.round(position.y);
              if (saved && (saved.x !== x || saved.y !== y)) updateMutate({ id, x, y });
            })
          }
          onNodeDoubleClick={(_event, node) => node.id !== DRAFT_ID && setEditingId(node.id)}
          onDelete={({ nodes: gone, edges: goneEdges }) => {
            const elementIds = gone.map((node) => node.id);
            // Le serveur supprime lui-même les liens d'une note supprimée.
            const linkIds = goneEdges
              .filter((edge) => !elementIds.includes(edge.source) && !elementIds.includes(edge.target))
              .map((edge) => edge.id);
            remove.mutate({ elementIds, linkIds });
          }}
          deleteKeyCode={['Delete', 'Backspace']}
          zoomOnDoubleClick={false}
          connectionRadius={36}
          fitView={fitOnOpen}
          fitViewOptions={{ maxZoom: 1, padding: 0.2 }}
          minZoom={0.2}
          ariaLabelConfig={{
            'controls.zoomIn.ariaLabel': 'Zoomer',
            'controls.zoomOut.ariaLabel': 'Dézoomer',
            'controls.fitView.ariaLabel': 'Tout afficher',
          }}
        >
          <Background variant={BackgroundVariant.Lines} gap={148} color="var(--paper-line)" />
          <Controls showInteractive={false} position="bottom-left" />
          {workshop.elements.length === 0 && !draft && (
            <Panel position="top-center" className="empty-board">
              <h2>Le board est vide</h2>
              <p>
                Commencez par les faits métier : prenez une note <strong>Event</strong> à gauche et écrivez ce qui s'est
                passé, par exemple «&nbsp;OrderPlaced&nbsp;».
              </p>
            </Panel>
          )}
          {selectionSize > 0 && !editingId && (
            <Panel position="bottom-center" className="selection-bar">
              {selectedNodes.length === 1 && selectedEdges.length === 0 && (
                <button type="button" className="quiet" onClick={() => setEditingId(selectedNodes[0]!.id)}>
                  Renommer
                </button>
              )}
              <button
                type="button"
                className="quiet danger"
                onClick={() => void flow.deleteElements({ nodes: selectedNodes, edges: selectedEdges })}
              >
                Supprimer {selectionSize > 1 && `(${selectionSize})`}
              </button>
            </Panel>
          )}
        </ReactFlow>
      </div>
    </div>
  );
}
