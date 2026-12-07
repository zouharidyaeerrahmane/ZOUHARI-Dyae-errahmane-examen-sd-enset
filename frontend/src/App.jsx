import { NavLink, Navigate, Route, Routes } from 'react-router-dom';
import BeneficiariesPage from './pages/BeneficiariesPage.jsx';
import TransfersPage from './pages/TransfersPage.jsx';
import ChatbotPage from './pages/ChatbotPage.jsx';

const NAV_ITEMS = [
  { to: '/beneficiaries', label: 'Bénéficiaires', icon: '👥' },
  { to: '/transfers', label: 'Virements', icon: '💸' },
  { to: '/chatbot', label: 'Assistant IA', icon: '🤖' },
];

export default function App() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-logo">EB</div>
          <div>
            <div className="brand-name">ENSET Banque</div>
            <div className="brand-sub">Espace client</div>
          </div>
        </div>

        <nav className="nav">
          {NAV_ITEMS.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
            >
              <span className="nav-icon">{item.icon}</span>
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <span className="pulse" />
          Micro-services · CQRS / Event Sourcing
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <h1>Gestion bancaire distribuée</h1>
            <p>POC Examen Systèmes Distribués Agentiques — ENSET Mohammedia</p>
          </div>
          <div className="user-chip">
            <span className="avatar">DZ</span>
            <div>
              <strong>Dyae Errahmane ZOUHARI</strong>
              <small>Client particulier</small>
            </div>
          </div>
        </header>

        <div className="content">
          <Routes>
            <Route path="/" element={<Navigate to="/beneficiaries" replace />} />
            <Route path="/beneficiaries" element={<BeneficiariesPage />} />
            <Route path="/transfers" element={<TransfersPage />} />
            <Route path="/chatbot" element={<ChatbotPage />} />
            <Route path="*" element={<Navigate to="/beneficiaries" replace />} />
          </Routes>
        </div>
      </main>
    </div>
  );
}
