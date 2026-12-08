import React, { useCallback, useEffect, useState } from 'react';
import { adminApi, extractErrorMessage } from '../services/api.js';

export default function AdminDashboard() {
  const [applications, setApplications] = useState([]);
  const [placements, setPlacements] = useState([]);
  const [activeTab, setActiveTab] = useState('applications');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadAdminData = useCallback(async () => {
    try {
      setLoading(true);
      setError('');
      const [appsData, placementsData] = await Promise.all([
        adminApi.getAllApplications(),
        adminApi.getAllPlacements()
      ]);
      setApplications(appsData);
      setPlacements(placementsData);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to fetch administrative placement records.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAdminData();
  }, [loadAdminData]);

  if (loading) {
    return (
      <div className="container">
        <div className="card">Loading placement offers and student applications...</div>
      </div>
    );
  }

  return (
    <main className="container">
      {error && <div className="alert alert-error">{error}</div>}

      <section className="card">
        <div className="profile-header">
          <div>
            <h1 style={{ margin: '0 0 6px', fontSize: '1.45rem' }}>
              Placement Officer Dashboard
            </h1>
            <p style={{ margin: 0, color: 'var(--muted)', fontSize: '0.9rem' }}>
              Review all campus placement offers, verify applicant CGPAs, and download student CVs.
            </p>
          </div>
          <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
            <span className="stat-chip">Total Offers: {placements.length}</span>
            <span className="stat-chip">Total Applications: {applications.length}</span>
            <button type="button" className="btn btn-outline" onClick={loadAdminData}>
              Refresh
            </button>
          </div>
        </div>
      </section>

      <div className="tabs">
        <button
          type="button"
          className={`tab-btn ${activeTab === 'applications' ? 'active' : ''}`}
          onClick={() => setActiveTab('applications')}
        >
          All Student Applications ({applications.length})
        </button>
        <button
          type="button"
          className={`tab-btn ${activeTab === 'placements' ? 'active' : ''}`}
          onClick={() => setActiveTab('placements')}
        >
          All Placement Offers ({placements.length})
        </button>
      </div>

      {activeTab === 'applications' && (
        <section className="card">
          <h2 style={{ marginTop: 0, fontSize: '1.15rem' }}>Student Applications</h2>
          {applications.length === 0 ? (
            <p style={{ color: 'var(--muted)', marginBottom: 0 }}>
              No student applications have been submitted yet.
            </p>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Student</th>
                    <th>Domain &amp; Specialisation</th>
                    <th>Computed CGPA</th>
                    <th>Organisation &amp; Profile</th>
                    <th>Applied Date</th>
                    <th>Status</th>
                    <th>About</th>
                    <th>CV</th>
                  </tr>
                </thead>
                <tbody>
                  {applications.map((app) => (
                    <tr key={app.applicationId}>
                      <td>
                        <strong>{app.studentName}</strong>
                        <div style={{ fontSize: '0.78rem', color: 'var(--muted)' }}>
                          {app.rollNumber} &bull; {app.studentEmail}
                        </div>
                      </td>
                      <td>
                        {app.domainProgram}
                        <div style={{ fontSize: '0.78rem', color: 'var(--muted)' }}>
                          {app.specialisationName}
                        </div>
                      </td>
                      <td>
                        <strong>{Number(app.computedCgpa).toFixed(2)}</strong>
                        <div style={{ fontSize: '0.76rem', color: 'var(--muted)' }}>
                          Min: {Number(app.minimumGrade).toFixed(2)}
                        </div>
                      </td>
                      <td>
                        <strong>{app.organisationName}</strong>
                        <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>
                          {app.profile}
                        </div>
                      </td>
                      <td>{app.appliedDate}</td>
                      <td>
                        <span className="badge badge-warning">{app.acceptance}</span>
                      </td>
                      <td style={{ maxWidth: 220 }}>{app.about || '-'}</td>
                      <td>
                        <a
                          href={adminApi.getCvDownloadUrl(app.cvDownloadUrl)}
                          target="_blank"
                          rel="noreferrer"
                          className="btn btn-primary"
                          style={{ padding: '6px 12px', fontSize: '0.8rem' }}
                        >
                          Download CV
                        </a>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {activeTab === 'placements' && (
        <section className="card">
          <h2 style={{ marginTop: 0, fontSize: '1.15rem' }}>All Configured Placement Offers</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Organisation</th>
                  <th>Profile &amp; Description</th>
                  <th>Intake</th>
                  <th>Min CGPA</th>
                  <th>Eligibility Filters (Domain | Specialisation)</th>
                </tr>
              </thead>
              <tbody>
                {placements.map((offer) => (
                  <tr key={offer.placementId}>
                    <td>#{offer.placementId}</td>
                    <td>
                      <strong>{offer.organisationName}</strong>
                      <div style={{ fontSize: '0.76rem', color: 'var(--muted)' }}>
                        {offer.organisationAddress}
                      </div>
                    </td>
                    <td style={{ maxWidth: 320 }}>
                      <strong>{offer.profile}</strong>
                      <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>
                        {offer.description}
                      </div>
                    </td>
                    <td>{offer.intake}</td>
                    <td>
                      <strong>{Number(offer.minimumGrade).toFixed(2)}</strong>
                    </td>
                    <td>
                      {offer.eligibleBranches && offer.eligibleBranches.length > 0 ? (
                        <ul style={{ margin: 0, paddingLeft: 18, fontSize: '0.8rem' }}>
                          {offer.eligibleBranches.map((branch, idx) => (
                            <li key={idx}>{branch}</li>
                          ))}
                        </ul>
                      ) : (
                        '-'
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </main>
  );
}
