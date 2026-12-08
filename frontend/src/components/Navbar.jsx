import React from 'react';

export default function Navbar({ user, onLogout }) {
  const isAdmin = user.role === 'ROLE_ADMIN';

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <div className="brand">
          <div className="brand-mark">ERP</div>
          <div>
            <p className="brand-title">Academic-ERP Placement Portal</p>
            <p className="brand-sub">
              {isAdmin ? 'Placement Office Administration' : 'Student Application Module'}
            </p>
          </div>
        </div>

        <div className="user-cluster">
          <span className={`role-pill ${isAdmin ? 'role-admin' : 'role-user'}`}>
            {user.roleLabel || (isAdmin ? 'ADMIN' : 'NORMAL USER')}
          </span>
          <div className="user-meta">
            <div className="user-name">{user.name}</div>
            <div className="user-email">{user.email}</div>
          </div>
          <button type="button" className="btn btn-outline" onClick={onLogout}>
            Sign Out
          </button>
        </div>
      </div>
    </header>
  );
}
