import React from 'react';
import { authApi } from '../services/api.js';

export default function LoginPage({ initialError }) {
  const handleGoogleSignIn = () => {
    window.location.href = authApi.getGoogleLoginUrl();
  };

  return (
    <div className="login-wrapper">
      <div className="login-card">
        <div className="brand-mark" style={{ margin: '0 auto', width: 48, height: 48, fontSize: '1.1rem' }}>
          ERP
        </div>
        <h1>Academic-ERP Placements</h1>
        <p>
          Sign in with your institutional Google account to view eligible placement offers, track
          applications, or manage campus recruitment.
        </p>

        {initialError && <div className="alert alert-error">{initialError}</div>}

        <button type="button" className="btn btn-primary google-btn" onClick={handleGoogleSignIn}>
          Sign in with Google
        </button>

        <div className="role-hint-box">
          <strong>Role-Based Access Control (OAuth 2.0):</strong>
          <ul style={{ margin: '8px 0 0', paddingLeft: 18 }}>
            <li>
              <strong>Normal User (Student):</strong> View dynamically computed CGPA, automatically
              filtered eligible offers, and apply with CV upload.
            </li>
            <li>
              <strong>Admin (Placement Officer):</strong> View all placement offers, student
              applications, computed CGPAs, and download CVs.
            </li>
          </ul>
        </div>
      </div>
    </div>
  );
}
