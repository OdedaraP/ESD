import React, { useEffect, useState } from 'react';
import { authApi } from './services/api.js';
import Navbar from './components/Navbar.jsx';
import LoginPage from './components/LoginPage.jsx';
import StudentDashboard from './components/StudentDashboard.jsx';
import AdminDashboard from './components/AdminDashboard.jsx';

export default function App() {
  const [user, setUser] = useState(null);
  const [checkingAuth, setCheckingAuth] = useState(true);
  const [oauthError, setOauthError] = useState('');

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const errParam = params.get('error');
    if (errParam) {
      setOauthError(errParam);
      window.history.replaceState({}, document.title, window.location.pathname);
    }

    authApi
      .getCurrentUser()
      .then((userData) => setUser(userData))
      .catch(() => setUser(null))
      .finally(() => setCheckingAuth(false));
  }, []);

  const handleLogout = async () => {
    try {
      await authApi.logout();
    } finally {
      setUser(null);
    }
  };

  if (checkingAuth) {
    return (
      <div className="login-wrapper">
        <div className="card">Verifying Google OAuth session...</div>
      </div>
    );
  }

  if (!user) {
    return <LoginPage initialError={oauthError} />;
  }

  return (
    <div className="app-shell">
      <Navbar user={user} onLogout={handleLogout} />
      {user.role === 'ROLE_ADMIN' ? <AdminDashboard /> : <StudentDashboard />}
    </div>
  );
}
