import React, { useState } from 'react';
import { extractErrorMessage, studentApi } from '../services/api.js';

const ALLOWED_EXTENSIONS = ['.pdf', '.doc', '.docx'];
const MAX_FILE_BYTES = 5 * 1024 * 1024;

export default function ApplyModal({ offer, profile, onClose, onSuccess }) {
  const [cvFile, setCvFile] = useState(null);
  const [about, setAbout] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const validateClientSide = () => {
    if (!cvFile) {
      return 'Please attach your CV file (.pdf, .doc, or .docx) before submitting.';
    }
    const lowerName = cvFile.name.toLowerCase();
    const hasValidExt = ALLOWED_EXTENSIONS.some((ext) => lowerName.endsWith(ext));
    if (!hasValidExt) {
      return `Invalid file format "${cvFile.name}". Only .pdf, .doc, and .docx files are allowed.`;
    }
    if (cvFile.size === 0) {
      return 'The selected CV file is empty.';
    }
    if (cvFile.size > MAX_FILE_BYTES) {
      return 'The selected CV exceeds the maximum allowed size of 5 MB.';
    }
    if (about.length > 1000) {
      return 'The "About" note must not exceed 1000 characters.';
    }
    return null;
  };

  const handleFileChange = (e) => {
    const selected = e.target.files?.[0] || null;
    setCvFile(selected);
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    const validationError = validateClientSide();
    if (validationError) {
      setError(validationError);
      return;
    }

    try {
      setSubmitting(true);
      const created = await studentApi.applyToOffer(offer.placementId, cvFile, about);
      onSuccess(created);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to submit placement application.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <div className="offer-company">{offer.organisationName}</div>
        <h2 style={{ margin: '4px 0 14px', fontSize: '1.25rem' }}>Apply: {offer.profile}</h2>

        <div
          style={{
            background: 'var(--surface-alt)',
            border: '1px solid var(--border)',
            borderRadius: 8,
            padding: '10px 14px',
            fontSize: '0.83rem',
            marginBottom: 16
          }}
        >
          <strong>Auto-Linked Student Profile Snapshot:</strong>
          <div style={{ color: 'var(--muted)', marginTop: 4 }}>
            {profile.fullName} ({profile.rollNumber}) &bull; {profile.domainProgram} (
            {profile.specialisationCode}) &bull; Computed CGPA:{' '}
            <strong>{Number(profile.computedCgpa).toFixed(2)}</strong>
          </div>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="cv-upload">Upload CV / Resume *</label>
            <input
              id="cv-upload"
              type="file"
              accept=".pdf,.doc,.docx"
              className="form-control"
              onChange={handleFileChange}
              disabled={submitting}
            />
            <div className="form-hint">Accepted formats: PDF, DOC, DOCX (Max 5 MB)</div>
          </div>

          <div className="form-group">
            <label htmlFor="about-note">About / Cover Note (Optional)</label>
            <textarea
              id="about-note"
              rows={4}
              className="form-control"
              placeholder="Briefly highlight relevant projects, internships, or interest in this role..."
              value={about}
              onChange={(e) => setAbout(e.target.value)}
              disabled={submitting}
            />
            <div className="form-hint">{about.length} / 1000 characters</div>
          </div>

          <div className="modal-actions">
            <button
              type="button"
              className="btn btn-outline"
              onClick={onClose}
              disabled={submitting}
            >
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Submitting...' : 'Submit Application'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
