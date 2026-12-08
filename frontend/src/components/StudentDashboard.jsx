import React, { useCallback, useEffect, useState } from 'react';
import { extractErrorMessage, studentApi } from '../services/api.js';
import ApplyModal from './ApplyModal.jsx';

export default function StudentDashboard() {
  const [profile, setProfile] = useState(null);
  const [eligibleOffers, setEligibleOffers] = useState([]);
  const [applications, setApplications] = useState([]);
  const [activeTab, setActiveTab] = useState('offers');
  const [showCourses, setShowCourses] = useState(true);
  const [selectedOffer, setSelectedOffer] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [successBanner, setSuccessBanner] = useState('');

  const loadDashboard = useCallback(async () => {
    try {
      setLoading(true);
      setError('');
      const [profileData, offersData, appsData] = await Promise.all([
        studentApi.getProfile(),
        studentApi.getEligiblePlacements(),
        studentApi.getMyApplications()
      ]);
      setProfile(profileData);
      setEligibleOffers(offersData);
      setApplications(appsData);
    } catch (err) {
      setError(extractErrorMessage(err, 'Unable to load student placement dashboard.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const handleApplicationSuccess = async (createdApp) => {
    setSelectedOffer(null);
    setSuccessBanner(
      `Application submitted successfully for "${createdApp.profile}" at ${createdApp.organisationName} (Status: ${createdApp.acceptance}).`
    );
    await loadDashboard();
  };

  if (loading) {
    return (
      <div className="container">
        <div className="card">Loading your academic profile and eligible placement offers...</div>
      </div>
    );
  }

  if (error && !profile) {
    return (
      <div className="container">
        <div className="card">
          <h2 style={{ marginTop: 0 }}>Student Profile Unavailable</h2>
          <div className="alert alert-error" style={{ marginBottom: 12 }}>
            {error}
          </div>
          <p style={{ color: 'var(--muted)', fontSize: '0.9rem', marginBottom: 0 }}>
            Ensure your signed-in Google email exists in the <code>Students</code> table, or sign
            out and sign in with a registered student or admin Google account.
          </p>
        </div>
      </div>
    );
  }

  return (
    <main className="container">
      {successBanner && <div className="alert alert-success">{successBanner}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      {/* Student Profile & Dynamically Computed CGPA Card */}
      {profile && (
        <section className="card">
          <div className="profile-header">
            <div>
              <span className="badge badge-success" style={{ marginBottom: 8 }}>
                Verified Student Record
              </span>
              <h1 style={{ margin: '0 0 4px', fontSize: '1.5rem' }}>{profile.fullName}</h1>
              <div style={{ color: 'var(--muted)', fontSize: '0.92rem' }}>
                Roll Number: <strong>{profile.rollNumber}</strong> &bull; {profile.email}
              </div>
            </div>

            <div className="cgpa-highlight">
              <div className="cgpa-label">Computed CGPA</div>
              <div className="cgpa-value">{Number(profile.computedCgpa).toFixed(2)}</div>
              <div className="cgpa-sub">{profile.totalCredits} Graded Credits</div>
            </div>
          </div>

          <div className="meta-grid">
            <div className="meta-item">
              <span>Domain / Program</span>
              <strong>
                {profile.domainProgram} (Batch {profile.domainBatch})
              </strong>
            </div>
            <div className="meta-item">
              <span>Specialisation</span>
              <strong>
                {profile.specialisationCode} &mdash; {profile.specialisationName}
              </strong>
            </div>
            <div className="meta-item">
              <span>Graduation Year</span>
              <strong>{profile.graduationYear || '-'}</strong>
            </div>
            <div className="meta-item">
              <span>Course Breakdown</span>
              <button
                type="button"
                className="btn btn-outline"
                style={{ padding: '4px 10px', fontSize: '0.8rem', marginTop: 4 }}
                onClick={() => setShowCourses((prev) => !prev)}
              >
                {showCourses ? 'Hide Courses' : `Show Courses (${profile.courses.length})`}
              </button>
            </div>
          </div>

          {showCourses && profile.courses && profile.courses.length > 0 && (
            <div className="table-wrap" style={{ marginTop: 18 }}>
              <table>
                <thead>
                  <tr>
                    <th>Course Code</th>
                    <th>Course Name</th>
                    <th>Term</th>
                    <th>Credits</th>
                    <th>Letter Grade</th>
                    <th>Grade Points</th>
                    <th>Credits &times; Points</th>
                  </tr>
                </thead>
                <tbody>
                  {profile.courses.map((c) => (
                    <tr key={c.courseCode}>
                      <td>
                        <strong>{c.courseCode}</strong>
                      </td>
                      <td>{c.courseName}</td>
                      <td>{c.term ?? '-'}</td>
                      <td>{c.credits}</td>
                      <td>
                        <span className="badge badge-success">{c.letterGrade}</span>
                      </td>
                      <td>{c.gradePoints != null ? Number(c.gradePoints).toFixed(2) : '-'}</td>
                      <td>{Number(c.weightedPoints).toFixed(2)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {/* Navigation Tabs */}
      <div className="tabs">
        <button
          type="button"
          className={`tab-btn ${activeTab === 'offers' ? 'active' : ''}`}
          onClick={() => setActiveTab('offers')}
        >
          Eligible Placement Offers ({eligibleOffers.length})
        </button>
        <button
          type="button"
          className={`tab-btn ${activeTab === 'applications' ? 'active' : ''}`}
          onClick={() => setActiveTab('applications')}
        >
          My Applications ({applications.length})
        </button>
      </div>

      {/* Tab 1: Eligible Placement Offers */}
      {activeTab === 'offers' && (
        <section>
          {eligibleOffers.length === 0 ? (
            <div className="card">
              No placement offers currently match your Domain, Specialisation, and Computed CGPA.
            </div>
          ) : (
            <div className="offers-grid">
              {eligibleOffers.map((offer) => (
                <article key={offer.placementId} className="offer-card">
                  <div>
                    <div className="offer-company">{offer.organisationName}</div>
                    <h3 className="offer-title">{offer.profile}</h3>
                    {offer.organisationAddress && (
                      <div
                        style={{
                          fontSize: '0.78rem',
                          color: 'var(--muted)',
                          marginBottom: 10
                        }}
                      >
                        {offer.organisationAddress}
                      </div>
                    )}
                    <p className="offer-desc">{offer.description}</p>
                  </div>

                  <div>
                    <div className="offer-stats">
                      <span className="stat-chip">
                        Min CGPA: {Number(offer.minimumGrade).toFixed(2)}
                      </span>
                      <span className="stat-chip">Intake: {offer.intake}</span>
                    </div>

                    {offer.applied ? (
                      <span className="badge badge-success">Applied &#10003;</span>
                    ) : (
                      <button
                        type="button"
                        className="btn btn-primary"
                        style={{ width: '100%' }}
                        onClick={() => {
                          setSuccessBanner('');
                          setSelectedOffer(offer);
                        }}
                      >
                        Apply Now
                      </button>
                    )}
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>
      )}

      {/* Tab 2: My Submitted Applications */}
      {activeTab === 'applications' && (
        <section className="card">
          <h2 style={{ marginTop: 0, fontSize: '1.15rem' }}>Submitted Placement Applications</h2>
          {applications.length === 0 ? (
            <p style={{ color: 'var(--muted)', marginBottom: 0 }}>
              You have not submitted any placement applications yet.
            </p>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Organisation</th>
                    <th>Profile</th>
                    <th>Applied Date</th>
                    <th>Status</th>
                    <th>About Note</th>
                    <th>Uploaded CV</th>
                  </tr>
                </thead>
                <tbody>
                  {applications.map((app) => (
                    <tr key={app.applicationId}>
                      <td>
                        <strong>{app.organisationName}</strong>
                      </td>
                      <td>{app.profile}</td>
                      <td>{app.appliedDate}</td>
                      <td>
                        <span
                          className={`badge ${
                            app.acceptance === 'ACCEPTED' ? 'badge-success' : 'badge-warning'
                          }`}
                        >
                          {app.acceptance}
                        </span>
                      </td>
                      <td>{app.about || '-'}</td>
                      <td>
                        <a
                          href={studentApi.getCvDownloadUrl(app.cvDownloadUrl)}
                          target="_blank"
                          rel="noreferrer"
                          className="btn btn-outline"
                          style={{ padding: '5px 10px', fontSize: '0.8rem' }}
                        >
                          {app.cvFileName || 'Download CV'}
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

      {selectedOffer && profile && (
        <ApplyModal
          offer={selectedOffer}
          profile={profile}
          onClose={() => setSelectedOffer(null)}
          onSuccess={handleApplicationSuccess}
        />
      )}
    </main>
  );
}
