import { useMutation, useQuery } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { collaborationApi } from '../api/collaboration';
import { modelingApi } from '../api/modeling';
import type { ExportDocument, ExportFormat } from '../api/types';
import { timeAgo } from '../ui/format';
import { useToast } from '../ui/Toasts';

const FORMATS: Record<ExportFormat, string> = { PLANTUML: 'PlantUML', JSON: 'JSON' };

export function ExportsTab({ workshopId }: { workshopId: string }) {
  const toast = useToast();
  const [pending, setPending] = useState<{ jobId: string; format: ExportFormat }[]>([]);
  const { data: exports = [] } = useQuery({
    queryKey: ['exports', workshopId],
    queryFn: () => collaborationApi.listExports(workshopId),
    refetchInterval: pending.length > 0 ? 1000 : 10_000,
  });

  useEffect(() => {
    setPending((jobs) => {
      const waiting = jobs.filter((job) => !exports.some((document) => document.id === job.jobId));
      return waiting.length === jobs.length ? jobs : waiting;
    });
  }, [exports]);

  const request = useMutation({
    mutationFn: (format: ExportFormat) => modelingApi.requestExport(workshopId, format),
    onSuccess: ({ jobId }, format) => setPending((jobs) => [...jobs, { jobId, format }]),
    onError: (error) => toast(error.message, 'error'),
  });

  const download = useMutation({
    mutationFn: async (document: ExportDocument) => {
      const url = URL.createObjectURL(await collaborationApi.downloadExport(document.id));
      const link = window.document.createElement('a');
      link.href = url;
      link.download = document.fileName;
      link.click();
      setTimeout(() => URL.revokeObjectURL(url), 1000);
    },
    onError: (error) => toast(error.message, 'error'),
  });

  return (
    <>
      <p className="hint">L'export est préparé en arrière-plan : vous pouvez continuer à travailler.</p>
      <div className="button-row">
        {(Object.keys(FORMATS) as ExportFormat[]).map((format) => (
          <button key={format} type="button" disabled={request.isPending} onClick={() => request.mutate(format)}>
            Exporter en {FORMATS[format]}
          </button>
        ))}
      </div>
      <ul className="rows">
        {pending.map((job) => (
          <li key={job.jobId}>
            <span>{FORMATS[job.format]}</span>
            <small>En préparation…</small>
          </li>
        ))}
        {exports.map((document) => (
          <li key={document.id}>
            <span>
              {FORMATS[document.format]} <small>{timeAgo(document.completedAt)}</small>
            </span>
            <button type="button" className="text-button" onClick={() => download.mutate(document)}>
              Télécharger
            </button>
          </li>
        ))}
      </ul>
    </>
  );
}
