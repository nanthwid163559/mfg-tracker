import { useState } from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import { NewOrderDialog } from './NewOrderDialog';

export function Layout() {
  const [showNew, setShowNew] = useState(false);

  const [refreshKey, setRefreshKey] = useState(0);

  return (
    <>
      <nav className="nav">
        <NavLink to="/" className="brand">🏭 MFG Tracker</NavLink>
        <NavLink to="/" end>Dashboard</NavLink>
        <NavLink to="/board">Board</NavLink>
        <NavLink to="/resources">Resources</NavLink>
        <button className="btn primary nav-cta" onClick={() => setShowNew(true)}>+ New order</button>
      </nav>
      <main key={refreshKey}>
        <Outlet />
      </main>
      {showNew && (
        <NewOrderDialog onClose={() => setShowNew(false)} onCreated={() => setRefreshKey((k) => k + 1)} />
      )}
    </>
  );
}
