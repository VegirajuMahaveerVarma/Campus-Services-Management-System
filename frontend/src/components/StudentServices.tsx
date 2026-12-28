import { FormEvent, useEffect, useState } from 'react';
import { serviceRequests } from '../services/api';
import type { ServiceRequest } from '../types';

const serviceTypes = [
  'Custodian Certificate',
  'Bonafide Certificate',
  'Transfer Certificate',
  'Bonafide and Conduct Certificate',
];

const date = (value?: string) => value
  ? new Date(value).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })
  : '—';

export default function StudentServices() {
  const [items, setItems] = useState<ServiceRequest[]>([]);
  const [serviceType, setServiceType] = useState(serviceTypes[0]);
  const [details, setDetails] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const loadRequests = async () => {
    setLoading(true);
    try {
      const response = await serviceRequests.mine();
      setItems(response.data);
      setError('');
    } catch {
      setError('Your service requests could not be loaded. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadRequests();
  }, []);

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setSubmitting(true);
    setError('');
    setSuccess('');

    try {
      await serviceRequests.create({ serviceType, details });
      setDetails('');
      setSuccess('Your request has been submitted. You can track its status below.');
      await loadRequests();
    } catch (requestError: any) {
      setError(requestError.response?.data?.message || 'The request could not be submitted. Please try again.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <>
      <div className="page-intro">
        <div>
          <span className="eyebrow">Student Services</span>
          <h1>Request a document</h1>
          <p>Submit a request for a common college document and track its progress.</p>
        </div>
      </div>

      <form className="panel form-grid create-panel" onSubmit={submit}>
        <div className="form-heading">
          <span className="eyebrow">New request</span>
          <h3>Choose a service</h3>
        </div>
        <label className="full">
          Document type
          <select required value={serviceType} onChange={event => setServiceType(event.target.value)}>
            {serviceTypes.map(type => <option key={type} value={type}>{type}</option>)}
          </select>
        </label>
        <label className="full">
          Additional details <span className="meta">(optional)</span>
          <textarea
            maxLength={2000}
            value={details}
            onChange={event => setDetails(event.target.value)}
            placeholder="Mention the purpose, deadline, or any details the office should know."
          />
        </label>
        {error && <div className="error full" role="alert">{error}</div>}
        {success && <div className="success full" role="status">{success}</div>}
        <div className="form-actions">
          <button className="primary" disabled={submitting}>
            {submitting ? 'Submitting…' : 'Submit request'}
          </button>
        </div>
      </form>

      <div className="section-heading" style={{ margin: '28px 0 14px' }}>
        <div>
          <span className="eyebrow">Request history</span>
          <h3>Your service requests</h3>
        </div>
        <button className="secondary" type="button" onClick={() => void loadRequests()} disabled={loading}>
          Refresh
        </button>
      </div>

      {loading ? <div className="empty">Loading your requests…</div> : items.length === 0 ? (
        <div className="empty">You have not submitted any document requests yet.</div>
      ) : (
        <div className="list">
          {items.map(item => (
            <article className="panel item" key={item.id}>
              <div className="item-main">
                <div className="item-top">
                  <span className={`badge service-status ${item.status}`}>{item.status.replaceAll('_', ' ')}</span>
                  <small>Submitted {date(item.createdAt)}</small>
                </div>
                <h3>{item.serviceType}</h3>
                <p>{item.details || 'No additional details provided.'}</p>
                {item.adminRemarks && <div className="service-remarks"><b>Office update:</b> {item.adminRemarks}</div>}
              </div>
            </article>
          ))}
        </div>
      )}
    </>
  );
}
