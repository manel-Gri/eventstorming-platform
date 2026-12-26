import '@fontsource-variable/instrument-sans/index.css';
import '@fontsource-variable/shantell-sans/index.css';
import '@xyflow/react/dist/base.css';
import './styles.css';

import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router';
import { ApiError } from './api/http';
import { useSession } from './auth/session';
import { AuthPage } from './pages/AuthPage';
import { BoardPage } from './pages/BoardPage';
import { WorkshopsPage } from './pages/WorkshopsPage';
import { ToastProvider } from './ui/Toasts';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      // Inutile de réessayer une requête refusée (403, 404…), seulement une panne.
      retry: (failures, error) => failures < 2 && !(error instanceof ApiError && error.status >= 400 && error.status < 500),
    },
  },
});

function App() {
  if (!useSession()) return <AuthPage />;
  return (
    <Routes>
      <Route path="/" element={<WorkshopsPage />} />
      <Route path="/workshops/:workshopId" element={<BoardPage />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <QueryClientProvider client={queryClient}>
      <ToastProvider>
        <BrowserRouter>
          <App />
        </BrowserRouter>
      </ToastProvider>
    </QueryClientProvider>
  </StrictMode>,
);
