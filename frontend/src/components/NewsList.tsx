import React, { useState, useEffect } from 'react';
import api from '../api';
import { ExternalLink, TrendingUp, TrendingDown, Minus } from 'lucide-react';

interface News {
    title: string;
    description: string;
    link: string;
    summary: string;
    sentiment: string;
    keywords: string[];
    source: string;
}

const NewsList: React.FC<{ initialKeyword?: string }> = ({ initialKeyword = '반포 자이' }) => {
    const [news, setNews] = useState<News[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchNews = async (keyword: string) => {
            setLoading(true);
            try {
                const res = await api.get(`/api/news/search?keyword=${encodeURIComponent(keyword)}`);
                setNews(res.data);
            } catch (err) {
                console.error(err);
            } finally {
                setLoading(false);
            }
        };
        fetchNews(initialKeyword);
    }, [initialKeyword]);

    const getSentimentIcon = (sentiment: string) => {
        switch (sentiment) {
            case 'POSITIVE': return <TrendingUp className="text-positive" size={16} />;
            case 'NEGATIVE': return <TrendingDown className="text-negative" size={16} />;
            default: return <Minus className="text-neutral" size={16} />;
        }
    };

    if (loading) return <div className="loading-state glass card">뉴스를 분석하고 있습니다...</div>;

    return (
        <div className="news-container">
            <header className="section-header">
                <h1>📰 실시간 부동산 뉴스</h1>
                <p>인공지능이 실시간으로 뉴스를 수집하고 시장 분위기를 분석합니다.</p>
            </header>

            <div className="news-list mt-24">
                {news.map((item, idx) => (
                    <div key={idx} className="news-card glass hover-lift">
                        <div className="news-badge">{item.source}</div>
                        <div className="news-content">
                            <h3>{item.title}</h3>
                            <p className="news-summary">{item.summary}</p>
                            <div className="news-meta">
                                <div className={`sentiment-tag ${item.sentiment.toLowerCase()}`}>
                                    {getSentimentIcon(item.sentiment)}
                                    <span>{item.sentiment}</span>
                                </div>
                                <div className="keywords-list">
                                    {item.keywords?.map(kw => (
                                        <span key={kw} className="kw-tag">#{kw}</span>
                                    ))}
                                </div>
                                <a href={item.link} target="_blank" rel="noopener noreferrer" className="link-btn">
                                    원문보기 <ExternalLink size={14} />
                                </a>
                            </div>
                        </div>
                    </div>
                ))}
            </div>

            <style>{`
        .news-list { display: flex; flex-direction: column; gap: 16px; }
        .news-card { padding: 20px; position: relative; overflow: hidden; }
        .news-badge { position: absolute; top: 12px; right: 12px; font-size: 0.7rem; background: rgba(255,255,255,0.1); padding: 2px 8px; border-radius: 4px; color: var(--text-secondary); }
        .news-summary { font-size: 0.9rem; color: var(--text-secondary); margin: 12px 0; line-height: 1.5; }
        .news-meta { display: flex; align-items: center; gap: 16px; margin-top: 16px; flex-wrap: wrap; }
        .sentiment-tag { display: flex; align-items: center; gap: 4px; font-size: 0.75rem; font-weight: 700; padding: 4px 8px; border-radius: 6px; }
        .sentiment-tag.positive { background: rgba(16, 185, 129, 0.1); color: var(--accent-green); }
        .sentiment-tag.negative { background: rgba(239, 68, 68, 0.1); color: #ef4444; }
        .sentiment-tag.neutral { background: rgba(148, 163, 184, 0.1); color: var(--text-secondary); }
        .keywords-list { display: flex; gap: 8px; }
        .kw-tag { font-size: 0.75rem; color: var(--accent-blue); opacity: 0.8; }
        .link-btn { margin-left: auto; display: flex; align-items: center; gap: 4px; font-size: 0.8rem; color: white; text-decoration: none; opacity: 0.6; transition: opacity 0.2s; }
        .link-btn:hover { opacity: 1; }
        .text-positive { color: var(--accent-green); }
        .text-negative { color: #ef4444; }
        .text-neutral { color: var(--text-secondary); }
        .hover-lift { transition: transform 0.2s; }
        .hover-lift:hover { transform: translateY(-4px); }
        .mt-24 { margin-top: 24px; }
      `}</style>
        </div>
    );
};

export default NewsList;
