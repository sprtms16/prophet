import React, { useState, useEffect } from 'react';
import { UserPlus, Trash2, Loader2 } from 'lucide-react';
import api from '../api';

interface BlacklistedUser {
    userId: string;
    reason: string;
    bannedAt: string;
    expiresAt: string | null;
}

const AdminPanel: React.FC = () => {
    const [blacklist, setBlacklist] = useState<BlacklistedUser[]>([]);
    const [loading, setLoading] = useState(true);
    const [newUserId, setNewUserId] = useState('');
    const [newReason, setNewReason] = useState('');

    useEffect(() => {
        fetchBlacklist();
    }, []);

    const fetchBlacklist = async () => {
        setLoading(true);
        try {
            const res = await api.get('/api/admin/blacklist');
            setBlacklist(res.data);
        } catch (err) {
            console.error(err);
        } finally {
            setLoading(false);
        }
    };

    const handleAdd = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!newUserId) return;
        try {
            await api.post('/api/admin/blacklist', { userId: newUserId, reason: newReason });
            setNewUserId('');
            setNewReason('');
            fetchBlacklist();
        } catch (err) {
            console.error(err);
        }
    };

    const handleDelete = async (userId: string) => {
        try {
            await api.delete(`/api/admin/blacklist/${userId}`);
            fetchBlacklist();
        } catch (err) {
            console.error(err);
        }
    };

    return (
        <div className="admin-panel">
            <header className="section-header">
                <h1>🛡️ 시스템 관리자</h1>
                <p>악성 유저 차단 및 시스템 설정을 관리합니다.</p>
            </header>

            <div className="card glass mb-24 mt-24">
                <h3>🚨 블랙리스트 등록</h3>
                <form onSubmit={handleAdd} className="admin-form mt-16">
                    <input
                        type="text"
                        placeholder="User ID (Discord)"
                        className="glass-input"
                        value={newUserId}
                        onChange={(e) => setNewUserId(e.target.value)}
                    />
                    <input
                        type="text"
                        placeholder="차단 사유..."
                        className="glass-input"
                        value={newReason}
                        onChange={(e) => setNewReason(e.target.value)}
                    />
                    <button type="submit" className="glass-btn primary">
                        <UserPlus size={18} /> <span>추가</span>
                    </button>
                </form>
            </div>

            <div className="card glass">
                <div className="flex-between">
                    <h3>🚫 현재 블랙리스트 목록</h3>
                    <button className="icon-btn-text" onClick={fetchBlacklist}>
                        <Loader2 size={16} className={loading ? 'animate-spin' : ''} /> 새로고침
                    </button>
                </div>

                <div className="table-container mt-16">
                    {loading ? (
                        <div className="loading-state">데이터를 불러오는 중...</div>
                    ) : (
                        <table className="admin-table">
                            <thead>
                                <tr>
                                    <th>User ID</th>
                                    <th>사유</th>
                                    <th>등록일</th>
                                    <th>만료일</th>
                                    <th>관리</th>
                                </tr>
                            </thead>
                            <tbody>
                                {blacklist.map(user => (
                                    <tr key={user.userId}>
                                        <td>{user.userId}</td>
                                        <td>{user.reason}</td>
                                        <td>{new Date(user.bannedAt).toLocaleDateString()}</td>
                                        <td>{user.expiresAt ? new Date(user.expiresAt).toLocaleDateString() : '영구'}</td>
                                        <td>
                                            <button className="delete-btn" onClick={() => handleDelete(user.userId)}>
                                                <Trash2 size={16} />
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                                {blacklist.length === 0 && (
                                    <tr>
                                        <td colSpan={5} className="empty-row">등록된 블랙리스트가 없습니다.</td>
                                    </tr>
                                )}
                            </tbody>
                        </table>
                    )}
                </div>
            </div>

            <style>{`
        .admin-form { display: grid; grid-template-columns: 1fr 2fr auto; gap: 12px; }
        .glass-input { background: rgba(255,255,255,0.05); border: 1px solid var(--border-color); border-radius: 8px; padding: 10px 16px; color: white; outline: none; transition: border 0.2s; }
        .glass-input:focus { border-color: var(--accent-blue); }
        .glass-btn { border-radius: 8px; padding: 10px 20px; border: none; cursor: pointer; display: flex; align-items: center; gap: 8px; }
        .glass-btn.primary { background: var(--accent-blue); color: white; font-weight: 600; }
        
        .admin-table { width: 100%; border-collapse: collapse; margin-top: 12px; }
        .admin-table th { text-align: left; padding: 12px; color: var(--text-secondary); font-size: 0.875rem; border-bottom: 1px solid var(--border-color); }
        .admin-table td { padding: 12px; border-bottom: 1px solid rgba(255,255,255,0.05); font-size: 0.875rem; }
        .delete-btn { background: transparent; border: none; color: #ef4444; cursor: pointer; padding: 4px; border-radius: 4px; transition: background 0.2s; }
        .delete-btn:hover { background: rgba(239, 68, 68, 0.1); }
        .empty-row { text-align: center; padding: 40px !important; color: var(--text-secondary); }
        .flex-between { display: flex; justify-content: space-between; align-items: center; }
        .icon-btn-text { background: transparent; border: none; color: var(--text-secondary); display: flex; align-items: center; gap: 6px; cursor: pointer; font-size: 0.8rem; }
        .mb-24 { margin-bottom: 24px; }
        .mt-24 { margin-top: 24px; }
        .mt-16 { margin-top: 16px; }
        .animate-spin { animation: spin 1s linear infinite; }
        @keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
      `}</style>
        </div>
    );
};

export default AdminPanel;
