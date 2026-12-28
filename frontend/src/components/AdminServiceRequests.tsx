import { useEffect, useMemo, useState } from 'react';
import { serviceRequests } from '../services/api';
import type { ServiceRequest, ServiceRequestStatus } from '../types';

const statuses: ServiceRequestStatus[] = ['SUBMITTED', 'IN_REVIEW', 'APPROVED', 'REJECTED', 'COMPLETED'];
const date = (value?: string) => value
  ? new Date(value).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })
  : '—';

type Draft = { status: ServiceRequestStatus; adminRemarks: string };

export default function AdminServiceRequests() {
  const [items, setItems] = useState<ServiceRequest[]>([]);
  const [drafts, setDrafts] = useState<Record<number, Draft>>({});
  const [query, setQuery] = useState('');
  const [filter, setFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [savingId, setSavingId] = useState<number | null>(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const loadRequests = async () => {
    setLoading(true);
    try {
      const response = await serviceRequests.all();
      setItems(response.data);
      setDrafts(Object.fromEntries(response.data.map((item: ServiceRequest) => [
        item.id,
        { status: item.status, adminRemarks: item.adminRemarks || '' },
      ])) as Record<number, Draft>);
      setError('');
    } catch {
      setError('Service requests could not be loaded. Check your admin session and try again.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadRequests();
  }, []);

  const filtered = useMemo(() => items.filter(item => {
    const matchesStatus = filter === 'ALL' || item.status === filter;
    const text = `${item.serviceType} ${item.studentEmail} ${item.details || ''}`.toLowerCase();
    return matchesStatus && text.includes(query.toLowerCase());
  }), [items, filter, query]);

  const updateDraft = (id: number, patch: Partial<Draft>) => {
    setDrafts(current => ({
      ...current,
      [id]: { ...current[id], ...patch },
    }));
  };

  const save = async (item: ServiceRequest) => {
    const draft = drafts[item.id] || { status: item.status, adminRemarks: item.adminRemarks || '' };
    setSavingId(item.id);
    setError('');
    setSuccess('');
    try {
      await serviceRequests.updateStatus(item.id, draft);
      setSuccess(`Updated ${item.serviceType} request from ${item.studentEmail}.`);
      await loadRequests();
    } catch (requestError: any) {
      setError(requestError.response?.data?.message || 'The request could not be updated.');
    } finally {
      setSavingId(null);
    }
  };

  return (
    <>
      <div className="page-intro">
        <div>
          <span className="eyebrow">Administration</span>
          <h1>Student service requests</h1>
          <p>Review document requests, update their status, and leave a note for the student.</p>
        </div>
      </div>

      {error && <div className="error page-error" role="alert">{error}</div>}
      {success && <div className="success page-error" role="status">{success}</div>}

      <div className="toolbar">
        <div className="search">
          <span>⌕</span>
          <input
            aria-label="Search service requests"
            placeholder="Search document type, student email, or details…"
            value={query}
            onChange={event => setQuery(event.target.value)}
          />
        </div>
        <div className="filter-group">
          {['ALL', ...statuses].map(status => (
            <button
              type="button"
              key={status}
              className={`filter ${filter === status ? 'active' : ''}`}
              onClick={() => setFilter(status)}
            >
              {status.replaceAll('_', ' ')}
            </button>
          ))}
        </div>
      </div>

      {loading ? <div className="empty">Loading service requests…</div> : filtered.length === 0 ? (
        <div className="empty">No service requests match this filter.</div>
      ) : (
        <div className="list">
          {filtered.map(item => {
            const draft = drafts[item.id] || { status: item.status, adminRemarks: item.adminRemarks || '' };
            return (
              <article className="panel service-request-card" key={item.id}>
                <div className="item-main">
                  <div className="item-top">
                    <span className={`badge service-status ${item.status}`}>{item.status.replaceAll('_', ' ')}</span>
                    <small>{date(item.createdAt)}</small>
                  </div>
                  <h3>{item.serviceType}</h3>
                  <p className="service-request-email">{item.studentEmail}</p>
                  <p>{item.details || 'No additional details provided.'}</p>
                </div>
                <div className="service-request-controls">
                  <label>
                    Request status
                    <select
                      value={draft.status}
                      onChange={event => updateDraft(item.id, { status: event.target.value as ServiceRequestStatus })}
                    >
                      {statuses.map(status => <option key={status} value={status}>{status.replaceAll('_', ' ')}</option>)}
                    </select>
                  </label>
                  <label>
                    Note for student
                    <textarea
                      maxLength={1000}
                      value={draft.adminRemarks}
                      onChange={event => updateDraft(item.id, { adminRemarks: event.target.value })}
                      placeholder="Add collection instructions or explain the decision."
                    />
                  </label>
                  <button className="primary" type="button" onClick={() => void save(item)} disabled={savingId === item.id}>
                    {savingId === item.id ? 'Saving…' : 'Save update'}
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}
    </>
  );
}
