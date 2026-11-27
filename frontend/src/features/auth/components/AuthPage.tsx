import { useState, type FormEvent } from 'react';
import { useNavigate } from '@tanstack/react-router';

import { authRepository } from '../api/authRepository';
import { onboardingRepository } from '../../onboarding/api';
import { useOnboarding } from '../../onboarding/context/useOnboarding';
import { workspaceRepository } from '../../workspaces/api/workspaceRepository';
import { Button } from '../../../shared/components/Button';
import { StockFlowLogo } from '../../../shared/components/StockFlowLogo';
import { ApiError } from '../../../shared/api/http';
import type { OnboardingState } from '../../onboarding/types/onboarding';

export function AuthPage() {
  const navigate = useNavigate();
  const { dispatch } = useOnboarding();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError('');
    setSubmitting(true);

    try {
      if (mode === 'register') {
        await authRepository.register({ email, password });
      } else {
        await authRepository.login(email, password);
      }

      const workspaces = await workspaceRepository.list();
      if (workspaces.length > 0) {
        workspaceRepository.select(workspaces[0].id);
        const state = await onboardingRepository.getState();
        const completedState: OnboardingState = {
          ...state,
          status: 'completed',
          currentStep: 'review',
          completedSteps: state.completedSteps.includes('review')
            ? state.completedSteps
            : [...state.completedSteps, 'review'],
          organization: {
            ...state.organization,
            name: workspaces[0].name,
          },
        };
        await onboardingRepository.saveState(completedState);
        dispatch({ type: 'HYDRATE', payload: completedState });
        await navigate({ to: '/' });
      } else {
        window.localStorage.removeItem('stockflow.workspaceId');
        const resetState = await onboardingRepository.reset();
        dispatch({ type: 'HYDRATE', payload: resetState });
        await navigate({ to: '/setup' });
      }
    } catch (submitError) {
      setError(submitError instanceof ApiError
        ? submitError.message
        : 'Could not connect to StockFlow. Check that the backend is running.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="flex min-h-screen items-center justify-center bg-surface-secondary px-5 py-12">
      <section className="w-full max-w-md rounded-2xl border border-border-subtle bg-surface p-8 shadow-sm">
        <StockFlowLogo markClassName="size-10" wordmarkClassName="text-base" subtitle="Inventory operations" />
        <h1 className="mt-8 text-2xl font-bold text-text-primary">
          {mode === 'login' ? 'Sign in to StockFlow' : 'Create your account'}
        </h1>
        <p className="mt-2 text-sm text-text-secondary">
          {mode === 'login'
            ? 'Use your account to open your workspace.'
            : 'Create an account, then set up your workspace.'}
        </p>

        <form className="mt-6 space-y-4" onSubmit={(event) => void handleSubmit(event)}>
          <label className="block text-sm font-medium text-text-primary" htmlFor="email">
            Email
            <input
              id="email"
              type="email"
              autoComplete="email"
              required
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              className="mt-1.5 min-h-11 w-full rounded-lg border border-border-subtle bg-white px-3 text-sm outline-none focus:border-brand-default focus:ring-4 focus:ring-brand-default/10"
            />
          </label>

          <label className="block text-sm font-medium text-text-primary" htmlFor="password">
            Password
            <input
              id="password"
              type="password"
              autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
              minLength={8}
              maxLength={100}
              required
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              className="mt-1.5 min-h-11 w-full rounded-lg border border-border-subtle bg-white px-3 text-sm outline-none focus:border-brand-default focus:ring-4 focus:ring-brand-default/10"
            />
          </label>

          {error && <p role="alert" className="text-sm text-danger">{error}</p>}

          <Button type="submit" disabled={submitting} className="w-full justify-center">
            {submitting ? 'Connecting…' : mode === 'login' ? 'Sign in' : 'Create account'}
          </Button>
        </form>

        <button
          type="button"
          className="mt-5 text-sm font-medium text-brand-default hover:underline"
          onClick={() => {
            setError('');
            setMode(mode === 'login' ? 'register' : 'login');
          }}
        >
          {mode === 'login' ? 'New to StockFlow? Create an account' : 'Already have an account? Sign in'}
        </button>
      </section>
    </main>
  );
}
