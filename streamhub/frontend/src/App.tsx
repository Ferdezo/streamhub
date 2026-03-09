import React, { useState, useEffect } from 'react';
import {
  PlayRequest,
  PlayResponse,
  Provider,
  Content,
  ProviderType,
  PROVIDER_CONFIG,
  SESSION_FIELDS,
  SessionFieldName,
  createSession,
  getFieldsForProvider,
  getSessionFieldValue,
  formatFieldValue,
  getEnumSelectable,
  getEnumLabel
} from './types/api';

const API_BASE = 'http://localhost:8080/api';

interface PlayerState {
  status: 'connecting' | 'playing' | 'error';
  content: Content;
  provider: Provider;
  result?: PlayResponse;
  error?: string;
}

const SessionInfo: React.FC<{ result: PlayResponse }> = ({ result }) => {
  const providerType = result.session.providerType as ProviderType;
  const fields = getFieldsForProvider(providerType);

  return (
    <div className="session-info">
      <p><strong>Session ID:</strong> {result.sessionId}</p>
      {fields.map(field => {
        const value = getSessionFieldValue(result.session, field);
        if (value === undefined) return null;
        return (
          <p key={field}>
            <strong>{SESSION_FIELDS[field].label}:</strong> {formatFieldValue(field, value)}
          </p>
        );
      })}
    </div>
  );
};

interface EnumSelectorProps {
  field: SessionFieldName;
  value: string;
  onChange: (value: string) => void;
}

const EnumSelector: React.FC<EnumSelectorProps> = ({ field, value, onChange }) => {
  const config = SESSION_FIELDS[field];
  if (!config.isEnum || !config.enumType) return null;

  const options = getEnumSelectable(config.enumType);

  return (
    <div className="quality-selector">
      <label>{config.label}:</label>
      <select value={value} onChange={e => onChange(e.target.value)}>
        {options.map(v => (
          <option key={v} value={v}>{getEnumLabel(config.enumType!, v)}</option>
        ))}
      </select>
    </div>
  );
};

function App() {
  const [providers, setProviders] = useState<Provider[]>([]);
  const [catalog, setCatalog] = useState<Content[]>([]);
  const [selectedProvider, setSelectedProvider] = useState<string>('all');
  const [userId, setUserId] = useState<string>('geralt-of-rivia');
  const [player, setPlayer] = useState<PlayerState | null>(null);
  const [enumValues, setEnumValues] = useState<Record<string, string>>({});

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

  const handlePlay = async (content: Content) => {
    const provider = providers.find(p => p.id === content.provider);
    if (!provider) return;

    const providerType = content.provider as ProviderType;
    const config = PROVIDER_CONFIG[providerType];

    setPlayer({ status: 'connecting', content, provider });

    const params: Record<string, string | undefined> = {
      contentId: content.contentId,
      title: content.title,
      userId
    };

    for (const field of config.fields) {
      const fieldConfig = SESSION_FIELDS[field as SessionFieldName];
      if (fieldConfig?.isEnum) {
        params[field] = enumValues[field] || (PROVIDER_CONFIG[providerType] as Record<string, unknown>)[`${field}Default`] as string;
      }
    }

    const request: PlayRequest = { session: createSession(providerType, params) };

    try {
      const response = await fetch(`${API_BASE}/play`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(request)
      });

      const result: PlayResponse = await response.json();
      if (response.ok) {
        setPlayer(prev => prev ? { ...prev, status: 'playing', result } : null);
      } else {
        setPlayer(prev => prev ? { ...prev, status: 'error', error: 'Request failed' } : null);
      }
    } catch (error) {
      setPlayer(prev => prev ? { ...prev, status: 'error', error: String(error) } : null);
    }
  };

  return (
    <div className="container">
      <header>
        <h1>StreamHub</h1>
        <p className="subtitle">Your VOD Aggregator</p>
      </header>

      <main>
        <section className="user-section">
          <label htmlFor="userId">{SESSION_FIELDS.userId.label}:</label>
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
              const config = PROVIDER_CONFIG[content.provider as ProviderType];
              return (
                <div key={content.contentId} className="content-card">
                  <div className="card-header" style={{ borderColor: provider?.color }}>
                    <h3>{content.title}</h3>
                    <span className="provider-tag">{provider?.name}</span>
                  </div>
                  {config?.fields
                    .filter(f => SESSION_FIELDS[f as SessionFieldName]?.isEnum)
                    .map(field => (
                      <EnumSelector
                        key={field}
                        field={field as SessionFieldName}
                        value={enumValues[field] || ''}
                        onChange={v => setEnumValues(prev => ({ ...prev, [field]: v }))}
                      />
                    ))}
                  <div className="card-actions">
                    <button
                      className="play-btn"
                      style={{ backgroundColor: provider?.color }}
                      onClick={() => handlePlay(content)}
                    >
                      Play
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
                <button className="close-btn" onClick={() => setPlayer(null)}>x</button>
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
                      <div className="play-icon">Play</div>
                      <span>Playing</span>
                    </>
                  )}
                  {player.status === 'error' && (
                    <span style={{ color: '#ff6b6b' }}>Error: {player.error}</span>
                  )}
                </div>
              </div>
              {player.result && <SessionInfo result={player.result} />}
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
