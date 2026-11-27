import {
  createRootRoute,
  Outlet,
  redirect,
  useNavigate,
} from '@tanstack/react-router';
import { useEffect } from 'react';
import { TanStackRouterDevtools } from '@tanstack/react-router-devtools';
import { getAccessToken } from '../shared/api/http';

function RootComponent() {
  const navigate = useNavigate();

  useEffect(() => {
    function handleUnauthorized() {
      void navigate({ to: '/auth' });
    }

    window.addEventListener('stockflow:unauthorized', handleUnauthorized);
    return () => window.removeEventListener('stockflow:unauthorized', handleUnauthorized);
  }, [navigate]);

  return (
    <>
      <Outlet />

      {import.meta.env.DEV && <TanStackRouterDevtools position="bottom-right" />}
    </>
  );
}

function NotFoundComponent() {
  return (
    <main className="grid min-h-screen place-items-center bg-app-bg px-5 py-12">
      <section className="w-full max-w-lg rounded-2xl border border-border-subtle bg-surface p-8 text-center shadow-sm">
        <span className="mx-auto grid size-12 place-items-center rounded-xl bg-brand-soft text-sm font-bold text-brand-default">404</span>
        <h1 className="mt-5 text-2xl font-semibold tracking-tight text-text-primary">Page not found</h1>
        <p className="mt-2 text-sm leading-6 text-text-secondary">That StockFlow page doesn’t exist or may have moved.</p>
        <a href="/" className="mt-6 inline-flex min-h-10 items-center rounded-lg bg-brand-default px-4 text-sm font-semibold text-white hover:bg-brand-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-default focus-visible:ring-offset-2">Back to overview</a>
      </section>
    </main>
  );
}

export const Route = createRootRoute({
  beforeLoad: ({ location }) => {
    if (location.pathname !== '/auth' && !getAccessToken()) {
      throw redirect({ to: '/auth' });
    }
  },
  component: RootComponent,
  notFoundComponent: NotFoundComponent,
});
