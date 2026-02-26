import React, { useState, useEffect } from 'react';
import { BarChart, Bar, XAxis, Tooltip, ResponsiveContainer } from 'recharts';
import api from '../api';

const Statistics: React.FC = () => {
    const [data, setData] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchData = async () => {
            try {
                const res = await api.get('/api/stats/weekly-top');
                setData(res.data);
            } catch (err) {
                console.error(err);
            } finally {
                setLoading(false);
            }
        };
        fetchData();
    }, []);

    if (loading) return <div className="loading-state glass card">통계 데이터를 분석 중입니다...</div>;

    return (
        <div className="stats-container">
            <header className="section-header">
                <h1>📊 인기 아파트 통계</h1>
                <p>최근 일주일간 가장 많이 언급되고 분석된 아파트입니다.</p>
            </header>

            <div className="stats-grid mt-24">
                <div className="card glass chart-card">
                    <h3>🔥 언급량 Top 5 (긍정/부정 비율)</h3>
                    <div className="chart-wrapper">
                        <ResponsiveContainer width="100%" height={300}>
                            <BarChart data={data} stackOffset="expand">
                                <XAxis dataKey="name" stroke="#94a3b8" fontSize={12} tickLine={false} axisLine={false} />
                                <Tooltip
                                    contentStyle={{ background: '#1e293b', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '12px' }}
                                    itemStyle={{ fontSize: '12px' }}
                                />
                                <Bar dataKey="positive" stackId="a" fill="#10b981" />
                                <Bar dataKey="negative" stackId="a" fill="#ef4444" />
                                <Bar dataKey="neutral" stackId="a" fill="#94a3b8" radius={[4, 4, 0, 0]} />
                            </BarChart>
                        </ResponsiveContainer>
                    </div>
                </div>

                <div className="card glass info-card">
                    <h3>🏆 금주의 호재 1위</h3>
                    <div className="highlight-apt">
                        <span className="rank-badge">#1</span>
                        <h2>{data[0]?.name || '트리마제'}</h2>
                        <div className="sentiment-score">
                            <span className="score-val">+92</span>
                            <span className="score-label">Sentiment Score</span>
                        </div>
                        <p>전주 대비 긍정 기사 24% 상승</p>
                    </div>
                </div>
            </div>

            <style>{`
                .stats-container { padding-top: 20px; }
                .stats-grid { display: grid; grid-template-columns: 2fr 1fr; gap: 24px; }
                .chart-card { padding: 24px; }
                .chart-wrapper { margin-top: 24px; height: 300px; }
                .info-card { padding: 32px; display: flex; flex-direction: column; justify-content: center; align-items: center; text-align: center; }
                .highlight-apt { display: flex; flex-direction: column; gap: 16px; align-items: center; }
                .rank-badge { background: var(--accent-blue); color: white; padding: 4px 12px; border-radius: 20px; font-weight: bold; font-size: 0.875rem; }
                .sentiment-score { display: flex; flex-direction: column; gap: 4px; margin: 12px 0; }
                .score-val { font-size: 3rem; font-weight: 800; color: var(--accent-green); line-height: 1; }
                .score-label { font-size: 0.75rem; color: var(--text-secondary); text-transform: uppercase; letter-spacing: 0.05em; }
                .mt-24 { margin-top: 24px; }
                
                @media (max-width: 1024px) {
                    .stats-grid { grid-template-columns: 1fr; }
                }
            `}</style>
        </div>
    );
};

export default Statistics;
