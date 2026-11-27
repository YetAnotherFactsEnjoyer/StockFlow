import { createFileRoute, useRouter } from '@tanstack/react-router';
import { useMemo, useState, type FormEvent } from 'react';
import { FiMail, FiPhone, FiPlus, FiTruck, FiX } from 'react-icons/fi';

import { supplierRepository } from '../../features/suppliers/api';
import type { Supplier } from '../../features/suppliers/types/supplier';
import type { SupplierInput } from '../../features/suppliers/api/supplierRepository';
import { Button } from '../../shared/components/Button';

export const Route = createFileRoute('/_app/suppliers')({
  loader: () => supplierRepository.listActive(),
  component: SuppliersPage,
});

const blankSupplier: SupplierInput = {
  name: '',
  contactName: '',
  email: '',
  phone: '',
  active: true,
};

function SuppliersPage() {
  const suppliers = Route.useLoaderData();
  const router = useRouter();
  const [query, setQuery] = useState('');
  const [editing, setEditing] = useState<Supplier | null>(null);
  const [creating, setCreating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const visibleSuppliers = useMemo(() => {
    const normalized = query.trim().toLowerCase();
    if (!normalized) return suppliers;
    return suppliers.filter((supplier) =>
      [supplier.name, supplier.contactName ?? '', supplier.email ?? '', supplier.phone ?? '']
        .some((value) => value.toLowerCase().includes(normalized)),
    );
  }, [query, suppliers]);

  function closeEditor() {
    setCreating(false);
    setEditing(null);
    setError('');
  }

  async function saveSupplier(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const input: SupplierInput = {
      name: String(form.get('name') ?? '').trim(),
      contactName: String(form.get('contactName') ?? '').trim(),
      email: String(form.get('email') ?? '').trim(),
      phone: String(form.get('phone') ?? '').trim(),
      active: true,
    };

    setSaving(true);
    setError('');
    try {
      if (editing) await supplierRepository.update(editing.id, input);
      else await supplierRepository.create(input);
      closeEditor();
      setNotice(editing ? `${input.name} was updated.` : `${input.name} was added.`);
      await router.invalidate();
    } catch (saveError) {
      setError(saveError instanceof Error ? saveError.message : 'Could not save this supplier. Try again.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <main className="mx-auto w-full max-w-7xl space-y-6 p-4 pb-12 sm:p-6 lg:p-8">
      <header className="flex flex-col gap-4 border-b border-border-subtle pb-5 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-text-primary">Suppliers</h1>
          <p className="mt-1 max-w-xl text-sm leading-6 text-text-secondary">
            Keep supplier contacts close to the products they provide.
          </p>
        </div>
        <Button leftIcon={<FiPlus className="size-4" />} onClick={() => { setCreating(true); setEditing(null); }}>
          Add supplier
        </Button>
      </header>

      {notice && (
        <div role="status" className="flex items-center justify-between rounded-xl border border-success/20 bg-success/5 px-4 py-3 text-sm font-medium text-success">
          <span>{notice}</span>
          <button type="button" onClick={() => setNotice('')} aria-label="Dismiss message" className="rounded p-1 hover:bg-success/10"><FiX /></button>
        </div>
      )}

      <section className="overflow-hidden rounded-2xl border border-border-subtle bg-surface">
        <div className="flex flex-col gap-3 border-b border-border-subtle p-4 sm:flex-row sm:items-center sm:justify-between sm:px-5">
          <div>
            <h2 className="font-semibold text-text-primary">Supplier directory</h2>
            <p className="mt-1 text-sm text-text-secondary">{suppliers.length} active {suppliers.length === 1 ? 'supplier' : 'suppliers'}</p>
          </div>
          <label className="block sm:w-72">
            <span className="sr-only">Search suppliers</span>
            <input
              type="search"
              value={query}
              onChange={(event) => setQuery(event.target.value)}
              placeholder="Search name or contact"
              className="min-h-10 w-full rounded-lg border border-border-subtle bg-surface px-3 text-sm text-text-primary outline-none placeholder:text-text-secondary focus:border-brand-default focus:ring-2 focus:ring-brand-default/15"
            />
          </label>
        </div>

        {visibleSuppliers.length > 0 ? (
          <div className="divide-y divide-border-subtle">
            {visibleSuppliers.map((supplier) => (
              <article key={supplier.id} className="flex flex-col gap-4 px-4 py-4 sm:flex-row sm:items-center sm:px-5">
                <div className="flex min-w-0 flex-1 items-center gap-3">
                  <span className="grid size-10 shrink-0 place-items-center rounded-xl bg-brand-soft text-brand-default"><FiTruck className="size-5" aria-hidden="true" /></span>
                  <div className="min-w-0">
                    <h3 className="truncate font-semibold text-text-primary">{supplier.name}</h3>
                    <p className="mt-0.5 truncate text-sm text-text-secondary">{supplier.contactName || 'No contact name'}</p>
                  </div>
                </div>
                <div className="flex min-w-0 flex-1 flex-wrap gap-x-6 gap-y-2 text-sm text-text-secondary">
                  {supplier.email ? <a className="inline-flex min-w-0 items-center gap-2 hover:text-brand-default" href={`mailto:${supplier.email}`}><FiMail className="size-4 shrink-0" /><span className="truncate">{supplier.email}</span></a> : <span className="text-text-secondary/70">No email</span>}
                  {supplier.phone ? <a className="inline-flex items-center gap-2 hover:text-brand-default" href={`tel:${supplier.phone}`}><FiPhone className="size-4 shrink-0" />{supplier.phone}</a> : null}
                </div>
                <Button variant="secondary" size="small" className="self-start sm:self-auto" onClick={() => { setEditing(supplier); setCreating(false); }}>
                  Edit details
                </Button>
              </article>
            ))}
          </div>
        ) : (
          <div className="px-6 py-14 text-center">
            <span className="mx-auto grid size-12 place-items-center rounded-xl bg-surface-secondary text-text-secondary"><FiTruck className="size-6" /></span>
            <h3 className="mt-4 font-semibold text-text-primary">{suppliers.length ? 'No suppliers match that search' : 'No suppliers added yet'}</h3>
            <p className="mx-auto mt-2 max-w-md text-sm leading-6 text-text-secondary">
              {suppliers.length ? 'Try a different name, email, or phone number.' : 'Add the businesses you buy from to link them to your products.'}
            </p>
            {!suppliers.length && <Button className="mt-5" leftIcon={<FiPlus className="size-4" />} onClick={() => setCreating(true)}>Add your first supplier</Button>}
          </div>
        )}
      </section>

      {(creating || editing) && (
        <div className="fixed inset-0 z-50 flex items-end justify-center bg-slate-950/40 p-0 backdrop-blur-[2px] sm:items-center sm:p-5" onMouseDown={(event) => { if (event.target === event.currentTarget && !saving) closeEditor(); }}>
          <section role="dialog" aria-modal="true" aria-labelledby="supplier-dialog-title" className="max-h-[92vh] w-full max-w-lg overflow-y-auto rounded-t-2xl border border-border-subtle bg-surface p-5 shadow-xl sm:rounded-2xl sm:p-6">
            <div className="flex items-start justify-between gap-4">
              <div>
                <h2 id="supplier-dialog-title" className="text-lg font-semibold text-text-primary">{editing ? 'Edit supplier' : 'Add supplier'}</h2>
                <p className="mt-1 text-sm text-text-secondary">Contact details are available when linking products.</p>
              </div>
              <button type="button" aria-label="Close" disabled={saving} onClick={closeEditor} className="rounded-lg p-2 text-text-secondary hover:bg-surface-secondary hover:text-text-primary"><FiX /></button>
            </div>
            <form className="mt-5 space-y-4" onSubmit={(event) => void saveSupplier(event)}>
              <Field label="Supplier name" name="name" required defaultValue={editing?.name ?? ''} autoFocus />
              <Field label="Contact name" name="contactName" defaultValue={editing?.contactName ?? ''} />
              <div className="grid gap-4 sm:grid-cols-2">
                <Field label="Email" name="email" type="email" defaultValue={editing?.email ?? ''} />
                <Field label="Phone" name="phone" type="tel" defaultValue={editing?.phone ?? ''} />
              </div>
              {error && <p role="alert" className="rounded-lg bg-danger/5 px-3 py-2 text-sm text-danger">{error}</p>}
              <div className="flex flex-col-reverse gap-2 border-t border-border-subtle pt-4 sm:flex-row sm:justify-end">
                <Button type="button" variant="ghost" disabled={saving} onClick={closeEditor}>Cancel</Button>
                <Button type="submit" loading={saving}>{editing ? 'Save changes' : 'Add supplier'}</Button>
              </div>
            </form>
          </section>
        </div>
      )}
    </main>
  );
}

function Field({ label, name, type = 'text', required = false, defaultValue, autoFocus = false }: {
  label: string;
  name: string;
  type?: string;
  required?: boolean;
  defaultValue: string;
  autoFocus?: boolean;
}) {
  return (
    <label className="block text-sm font-medium text-text-primary">
      {label}{required && <span className="ml-1 text-danger" aria-hidden="true">*</span>}
      <input
        name={name}
        type={type}
        required={required}
        maxLength={name === 'phone' ? 64 : 255}
        defaultValue={defaultValue}
        autoFocus={autoFocus}
        className="mt-1.5 min-h-11 w-full rounded-lg border border-border-subtle bg-surface px-3 text-sm outline-none focus:border-brand-default focus:ring-4 focus:ring-brand-default/10"
      />
    </label>
  );
}
