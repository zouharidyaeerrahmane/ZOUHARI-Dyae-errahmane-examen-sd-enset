import { useEffect, useRef, useState } from 'react';
import { api } from '../api.js';

const SUGGESTIONS = [
  'Liste mes bénéficiaires',
  'Combien de bénéficiaires ?',
  'Statistiques des virements',
  'Liste les virements en attente',
];

export default function ChatbotPage() {
  const [messages, setMessages] = useState([
    {
      role: 'assistant',
      text:
        'Bonjour ! Je suis votre assistant bancaire connecté aux micro-services via le protocole MCP. ' +
        'Posez-moi une question sur vos bénéficiaires ou vos virements.',
      tools: [],
    },
  ]);
  const [input, setInput] = useState('');
  const [conversationId] = useState(() => crypto.randomUUID());
  const [sending, setSending] = useState(false);
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, sending]);

  const send = async (text) => {
    const message = (text ?? input).trim();
    if (!message || sending) return;
    setMessages((current) => [...current, { role: 'user', text: message, tools: [] }]);
    setInput('');
    setSending(true);
    try {
      const response = await api.chat.send(message, conversationId);
      setMessages((current) => [
        ...current,
        { role: 'assistant', text: response.answer, tools: response.toolsUsed ?? [] },
      ]);
    } catch (e) {
      setMessages((current) => [
        ...current,
        { role: 'assistant', text: `Erreur : ${e.message}`, tools: [], error: true },
      ]);
    } finally {
      setSending(false);
    }
  };

  return (
    <section className="chat-page">
      <div className="page-head">
        <div>
          <h2>Assistant conversationnel</h2>
          <p>
            Agent IA → outils MCP exposés par <code>beneficiary-service</code> et{' '}
            <code>transfer-service</code>.
          </p>
        </div>
        <span className="badge green">MCP · SSE</span>
      </div>

      <div className="chat-layout">
        <div className="card chat-card">
          <div className="chat-messages">
            {messages.map((message, index) => (
              <div key={index} className={`bubble-row ${message.role}`}>
                <div className={`bubble ${message.error ? 'error' : ''}`}>
                  <div className="bubble-text">{message.text}</div>
                  {message.tools?.length > 0 && (
                    <div className="tool-tags">
                      {message.tools.map((tool) => (
                        <span key={tool} className="tool-tag">
                          🔧 {tool}
                        </span>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            ))}
            {sending && (
              <div className="bubble-row assistant">
                <div className="bubble typing">
                  <span />
                  <span />
                  <span />
                </div>
              </div>
            )}
            <div ref={bottomRef} />
          </div>

          <form
            className="chat-input"
            onSubmit={(event) => {
              event.preventDefault();
              send();
            }}
          >
            <input
              value={input}
              onChange={(e) => setInput(e.target.value)}
              placeholder="Ex. : liste les virements en attente…"
              maxLength={1000}
            />
            <button className="btn primary" type="submit" disabled={sending || !input.trim()}>
              Envoyer
            </button>
          </form>
        </div>

        <aside className="card chat-side">
          <h3>Exemples de questions</h3>
          <p className="muted">
            Le chatbot sélectionne automatiquement l’outil MCP adapté puis met en forme le résultat.
          </p>
          <div className="suggestions">
            {SUGGESTIONS.map((suggestion) => (
              <button key={suggestion} className="suggestion" onClick={() => send(suggestion)}>
                {suggestion}
              </button>
            ))}
          </div>

          <div className="mcp-flow">
            <h4>Chaîne d’exécution</h4>
            <ol>
              <li>Détection d’intention</li>
              <li>Planification de l’outil MCP</li>
              <li>Appel JSON-RPC (SSE)</li>
              <li>Synthèse de la réponse</li>
            </ol>
          </div>
        </aside>
      </div>
    </section>
  );
}
