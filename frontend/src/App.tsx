import React, { useState, useEffect } from 'react';
import { Newspaper, BarChart3, ShieldAlert, LayoutDashboard, Search, Bell, LogIn, LogOut, Menu, X } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';
import api from './api';
import NewsList from './components/NewsList';
import Statistics from './components/Statistics';
import AdminPanel from './components/AdminPanel';

const App: React.FC = () => {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [isSidebarOpen, setSidebarOpen] = useState(true);
  const [user, setUser] = useState<{ name: string; avatar: string } | null>(null);

  const tabs = [
    { id: 'dashboard', label: '대시보드', icon: LayoutDashboard },
    { id: 'news', label: '실시간 뉴스', icon: Newspaper },
    { id: 'statistics', label: '인기 아파트', icon: BarChart3 },
    { id: 'admin', label: '블랙리스트 관리', icon: ShieldAlert },
  ];

  useEffect(() => {
    // Check auth status
    api.get('/api/user/me')
      .then(res => {
        if (res.data.authenticated) {
          setUser({ name: res.data.name, avatar: res.data.avatar });
        }
      })
      .catch(() => { });
  }, []);

  const renderContent = () => {
    switch (activeTab) {
      case 'dashboard':
        return (
          <div className="dashboard-grid">
            <div className="card glass long-card">
              <div className="welcome-banner">
                <h1>🏠 Real Estate Prophet</h1>
                <p>당신의 소중한 자산을 위한 인공지능 뉴스 분석 플랫폼입니다.</p>
                <div className="quick-stats">
                  <div className="q-stat">
                    <span className="q-val">2.4k</span>
                    <span className="q-label">Daily Analysis</span>
                  </div>
                  <div className="q-stat">
                    <span className="q-val">84%</span>
                    <span className="q-label">Accuracy Rate</span>
                  </div>
                </div>
              </div>
            </div>
            <div className="card glass small-card">
              <h3>🚨 긴급 알림</h3>
              <div className="alert-list">
                <div className="alert-item">
                  <p>반포 지역 뉴스 급증 중</p>
                  <span>2분 전</span>
                </div>
              </div>
            </div>
            <div className="card glass full-width">
              <h3>🔥 실시간 인기 아파트</h3>
              <div className="mini-stats-grid">
                {['반포 자이', '헬리오시티', '트리마제', '엘스'].map(name => (
                  <div key={name} className="mini-stat glass">
                    <span className="mini-name">{name}</span>
                    <span className="mini-trend positive">+12.5%</span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        );
      case 'news': return <NewsList />;
      case 'statistics': return <Statistics />;
      case 'admin': return <AdminPanel />;
      default: return null;
    }
  };

  return (
    <div className="layout">
      {/* Sidebar */}
      <aside className={`sidebar glass ${isSidebarOpen ? 'open' : 'closed'}`}>
        <div className="sidebar-header">
          <div className="logo">
            <div className="logo-icon">P</div>
            <span className="logo-text">Prophet</span>
          </div>
          <button className="mobile-toggle" onClick={() => setSidebarOpen(false)}>
            <X size={20} />
          </button>
        </div>

        <nav className="nav-list">
          {tabs.map((tab) => (
            <button
              key={tab.id}
              className={`nav-item ${activeTab === tab.id ? 'active' : ''}`}
              onClick={() => setActiveTab(tab.id)}
            >
              <tab.icon size={20} />
              <span className="nav-label">{tab.label}</span>
            </button>
          ))}
        </nav>

        <div className="sidebar-footer">
          {user ? (
            <div className="user-profile glass">
              <img src={user.avatar} alt="avatar" className="avatar" />
              <div className="user-info">
                <p className="username">{user.name}</p>
                <button className="logout-btn"><LogOut size={14} /> 로그아웃</button>
              </div>
            </div>
          ) : (
            <button className="login-btn glass" onClick={() => window.location.href = '/oauth2/authorization/discord'}>
              <LogIn size={20} /> <span>디코로 로그인</span>
            </button>
          )}
        </div>
      </aside>

      {/* Main Content */}
      <main className="main-content">
        <header className="top-bar">
          <button className="desktop-toggle" onClick={() => setSidebarOpen(!isSidebarOpen)}>
            <Menu size={24} />
          </button>

          <div className="search-bar glass">
            <Search size={18} />
            <input type="text" placeholder="아파트 검색..." />
          </div>

          <div className="header-actions">
            <button className="icon-btn glass"><Bell size={20} /></button>
          </div>
        </header>

        <section className="content-area">
          <AnimatePresence mode="wait">
            <motion.div
              key={activeTab}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              transition={{ duration: 0.2 }}
            >
              {renderContent()}
            </motion.div>
          </AnimatePresence>
        </section>
      </main>

      <style>{`
        .layout {
          display: flex;
          min-height: 100vh;
        }

        .sidebar {
          width: 260px;
          height: 100vh;
          display: flex;
          flex-direction: column;
          padding: 24px;
          position: sticky;
          top: 0;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          border-radius: 0 24px 24px 0;
          z-index: 100;
        }

        .sidebar.closed {
          width: 80px;
          padding: 24px 12px;
        }

        .sidebar.closed .logo-text,
        .sidebar.closed .nav-label,
        .sidebar.closed .user-info {
          display: none;
        }

        .sidebar-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 48px;
        }

        .logo {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .logo-icon {
          width: 32px;
          height: 32px;
          background: linear-gradient(135deg, var(--accent-blue), var(--accent-green));
          border-radius: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-weight: bold;
          color: white;
        }

        .logo-text {
          font-size: 1.25rem;
          font-weight: 700;
          letter-spacing: -0.025em;
        }

        .nav-list {
          display: flex;
          flex-direction: column;
          gap: 8px;
          flex: 1;
        }

        .nav-item {
          display: flex;
          align-items: center;
          gap: 12px;
          padding: 12px 16px;
          border-radius: 12px;
          background: transparent;
          border: none;
          color: var(--text-secondary);
          cursor: pointer;
          transition: all 0.2s;
          text-align: left;
          width: 100%;
        }

        .nav-item:hover, .nav-item.active {
          background: rgba(255, 255, 255, 0.05);
          color: var(--text-primary);
        }

        .nav-item.active {
          color: var(--accent-blue);
          box-shadow: inset 0 0 0 1px var(--border-color);
        }

        .sidebar-footer {
          margin-top: auto;
        }

        .login-btn {
          width: 100%;
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 10px;
          padding: 12px;
          border: none;
          color: white;
          cursor: pointer;
          font-weight: 600;
        }

        .main-content {
          flex: 1;
          padding: 24px 48px;
          max-width: 1400px;
          margin: 0 auto;
        }

        .top-bar {
          display: flex;
          align-items: center;
          gap: 24px;
          margin-bottom: 40px;
        }

        .search-bar {
          flex: 1;
          display: flex;
          align-items: center;
          padding: 10px 16px;
          gap: 12px;
        }

        .search-bar input {
          background: transparent;
          border: none;
          color: white;
          width: 100%;
          outline: none;
        }

        .icon-btn {
          width: 44px;
          height: 44px;
          display: flex;
          align-items: center;
          justify-content: center;
          border: none;
          color: var(--text-secondary);
          cursor: pointer;
        }

        .desktop-toggle, .mobile-toggle {
          background: transparent;
          border: none;
          color: var(--text-secondary);
          cursor: pointer;
        }

        .mobile-toggle {
          display: none;
        }

        .card {
          padding: 24px;
          border-radius: 20px;
        }

        .dashboard-grid {
          display: grid;
          grid-template-columns: 2fr 1fr;
          gap: 24px;
        }

        .welcome-banner { padding: 20px; }
        .welcome-banner h1 { font-size: 2.5rem; margin-bottom: 12px; background: linear-gradient(90deg, #fff, #94a3b8); -webkit-background-clip: text; -webkit-text-fill-color: transparent; }
        .quick-stats { display: flex; gap: 40px; margin-top: 32px; }
        .q-stat { display: flex; flex-direction: column; gap: 4px; }
        .q-val { font-size: 1.5rem; font-weight: 800; color: var(--accent-blue); }
        .q-label { font-size: 0.75rem; color: var(--text-secondary); text-transform: uppercase; }
        
        .full-width { grid-column: 1 / -1; }
        .mini-stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 16px; margin-top: 20px; }
        .mini-stat { padding: 16px; display: flex; justify-content: space-between; align-items: center; }
        .mini-name { font-weight: 500; }
        .mini-trend positive { color: var(--accent-green); }
        
        .alert-list { display: flex; flex-direction: column; gap: 12px; margin-top: 16px; }
        .alert-item { padding: 12px; background: rgba(239, 68, 68, 0.1); border-radius: 12px; display: flex; justify-content: space-between; align-items: center; font-size: 0.875rem; }
        .alert-item span { font-size: 0.75rem; color: var(--text-secondary); }

        @media (max-width: 1024px) {
          .dashboard-grid {
            grid-template-columns: 1fr;
          }
          .sidebar {
            position: fixed;
            left: -260px;
          }
          .sidebar.open {
            left: 0;
          }
          .mobile-toggle {
            display: block;
          }
        }
      `}</style>
    </div>
  );
};

export default App;
