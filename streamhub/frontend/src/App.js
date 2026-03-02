import React, { useState, useEffect } from 'react';

const API_BASE = 'http://localhost:8080/api';

// Netflix-specific: displays quality (other providers don't have this)
const SessionInfoNetflix = ({ result, userId }) => (
    <div className="session-info">
        <p><strong>Session ID:</strong> {result.sessionId}</p>
        <p><strong>Title:</strong> {result.title}</p>
        <p><strong>User:</strong> {userId}</p>
        <p><strong>Quality:</strong> {result.quality || 'HD'}</p>
    </div>
);

const SessionInfoHBO = ({ result, userId }) => (
    <div className="session-info">
        <p><strong>Session ID:</strong> {result.sessionId}</p>
        <p><strong>Title:</strong> {result.title}</p>
        <p><strong>User:</strong> {userId}</p>
    </div>
);

const SessionInfoAmazon = ({ result, userId }) => (
    <div className="session-info">
        <p><strong>Session ID:</strong> {result.sessionId}</p>
        <p><strong>Title:</strong> {result.title}</p>
        <p><strong>User:</strong> {userId}</p>
    </div>
);

const getSessionInfoComponent = (provider) => {
    switch (provider) {
        case 'netflix': return SessionInfoNetflix;
        case 'hbo': return SessionInfoHBO;
        case 'amazon': return SessionInfoAmazon;
        default: return SessionInfoNetflix;
    }
};

function App() {
    const [providers, setProviders] = useState([]);
    const [catalog, setCatalog] = useState([]);
    const [selectedProvider, setSelectedProvider] = useState('all');
    const [userId, setUserId] = useState('geralt-of-rivia');
    const [player, setPlayer] = useState(null);
    const [netflixQuality, setNetflixQuality] = useState('HD');  // Netflix-specific state

    useEffect(() => {
        fetch(`${API_BASE}/providers`)
            .then(res => res.json())
            .then(setProviders);

        fetch(`${API_BASE}/catalog`)
            .then(res => res.json())
            .then(setCatalog);
    }, []);

    const filteredCatalog = selectedProvider === 'all'
        ? catalog
        : catalog.filter(c => c.provider === selectedProvider);

    const handlePlay = async (content) => {
        const provider = providers.find(p => p.id === content.provider);
        setPlayer({ status: 'connecting', content, provider });

        const requestBody = {
            provider: content.provider,
            contentId: content.contentId,
            title: content.title,
            userId
        };

        // Netflix-specific: include quality in request
        if (content.provider === 'netflix') {
            requestBody.quality = netflixQuality;
        }

        try {
            const response = await fetch(`${API_BASE}/play`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(requestBody)
            });

            const result = await response.json();
            if (response.ok) {
                setPlayer(prev => ({ ...prev, status: 'playing', result }));
            } else {
                setPlayer(prev => ({ ...prev, status: 'error', error: result.error }));
            }
        } catch (error) {
            setPlayer(prev => ({ ...prev, status: 'error', error: error.message }));
        }
    };

    const SessionInfo = player ? getSessionInfoComponent(player.content.provider) : null;

    return (
        <div className="container">
            <header>
                <h1>StreamHub</h1>
                <p className="subtitle">Your VOD Aggregator</p>
            </header>

            <main>
                <section className="user-section">
                    <label htmlFor="userId">Watching as:</label>
                    <input
                        id="userId"
                        type="text"
                        value={userId}
                        onChange={e => setUserId(e.target.value)}
                        placeholder="Enter your username"
                    />
                </section>

                <section>
                    <h2 className="section-title">Filter by Provider</h2>
                    <div className="provider-buttons">
                        <button
                            className={`provider-btn all ${selectedProvider === 'all' ? 'active' : ''}`}
                            onClick={() => setSelectedProvider('all')}
                        >
                            All
                        </button>
                        {providers.map(provider => (
                            <button
                                key={provider.id}
                                className={`provider-btn ${selectedProvider === provider.id ? 'active' : ''}`}
                                style={{ backgroundColor: provider.color }}
                                onClick={() => setSelectedProvider(provider.id)}
                            >
                                {provider.name}
                            </button>
                        ))}
                    </div>
                </section>

                <section>
                    <h2 className="section-title">Available Content</h2>
                    <div className="catalog-grid">
                        {filteredCatalog.map(content => {
                            const provider = providers.find(p => p.id === content.provider);
                            return (
                                <div key={content.contentId} className="content-card">
                                    <div className="card-header" style={{ borderColor: provider?.color }}>
                                        <h3>{content.title}</h3>
                                        <span className="provider-tag">{provider?.name}</span>
                                    </div>
                                    {/* Netflix-specific: quality selector */}
                                    {content.provider === 'netflix' && (
                                        <div className="quality-selector">
                                            <label>Quality:</label>
                                            <select
                                                value={netflixQuality}
                                                onChange={e => setNetflixQuality(e.target.value)}
                                            >
                                                <option value="SD">SD</option>
                                                <option value="HD">HD</option>
                                                <option value="FULL_HD">Full HD</option>
                                                <option value="UHD_4K">4K UHD</option>
                                            </select>
                                        </div>
                                    )}
                                    <div className="card-actions">
                                        <button
                                            className="play-btn"
                                            style={{ backgroundColor: provider?.color }}
                                            onClick={() => handlePlay(content)}
                                        >
                                            ▶ Play
                                        </button>
                                    </div>
                                </div>
                            );
                        })}
                    </div>
                </section>

                {player && (
                    <div className="player-overlay" onClick={() => setPlayer(null)}>
                        <div className="player" onClick={e => e.stopPropagation()}>
                            <div className="player-header" style={{ backgroundColor: player.provider.color }}>
                                <span>{player.provider.name}: {player.content.title}</span>
                                <button className="close-btn" onClick={() => setPlayer(null)}>×</button>
                            </div>
                            <div className="player-screen">
                                <div className={`player-status ${player.status === 'playing' ? 'playing' : ''}`}>
                                    {player.status === 'connecting' && (
                                        <>
                                            <div className="spinner" />
                                            <span>Connecting...</span>
                                        </>
                                    )}
                                    {player.status === 'playing' && (
                                        <>
                                            <div className="play-icon">▶</div>
                                            <span>Playing</span>
                                        </>
                                    )}
                                    {player.status === 'error' && (
                                        <span style={{ color: '#ff6b6b' }}>Error: {player.error}</span>
                                    )}
                                </div>
                            </div>
                            {player.result && SessionInfo && (
                                <SessionInfo result={player.result} userId={userId} />
                            )}
                        </div>
                    </div>
                )}
            </main>

            <footer>
                <p>StreamHub Demo</p>
            </footer>
        </div>
    );
}

export default App;
