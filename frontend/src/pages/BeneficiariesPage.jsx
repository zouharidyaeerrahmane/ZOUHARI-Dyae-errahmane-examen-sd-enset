import { useEffect, useMemo, useState } from 'react';
import { api } from '../api.js';

const EMPTY_FORM = {
  nom: '',
  prenom: '',
  rib: '',
  typePersonne: 'PHYSIQUE',
};

export default function BeneficiariesPage() {
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [query, setQuery] = useState('');
  const [form, setForm] = useState(EMPTY_FORM);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [history, setHistory] = useState(null);

  const load = async (search = query) => {
    setLoading(true);
    setError('');
    try {
      setBeneficiaries(await api.beneficiaries.list(search));
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load('');
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const stats = useMemo(
    () => ({
      total: beneficiaries.length,
      physiques: beneficiaries.filter((b) => b.typePersonne === 'PHYSIQUE').length,
      morales: beneficiaries.filter((b) => b.typePersonne === 'MORALE').length,
    }),
    [beneficiaries]
  );

  const submit = async (event) => {
    event.preventDefault();
    setSubmitting(true);
    setError('');
    try {
      await api.beneficiaries.create(form);
      setForm(EMPTY_FORM);
      setShowForm(false);
      setNotice('Bénéficiaire créé : événement persistant dans l’Event Store.');
      await load('');
    } catch (e) {
      setError(e.message);
    } finally {
      setSubmitting(false);
    }
  };

  const remove = async (beneficiary) => {
    if (!window.confirm(`Supprimer ${beneficiary.prenom} ${beneficiary.nom} ?`)) return;
    try {
      await api.beneficiaries.remove(beneficiary.id);
      setNotice('Bénéficiaire supprimé (commande DeleteBeneficiaryCommand).');
      await load();
    } catch (e) {
      setError(e.message);
    }
  };

  const openHistory = async (beneficiary) => {
    try {
      setHistory({ beneficiary, data: await api.beneficiaries.history(beneficiary.id) });
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <section>
      <div className="page-head">
        <div>
          <h2>Bénéficiaires</h2>
          <p>Gestion CQRS : écriture par commandes Axon, lecture par projection JPA.</p>
        </div>
        <button className="btn primary" onClick={() => setShowForm((v) => !v)}>
          {showForm ? 'Fermer' : '+ Nouveau bénéficiaire'}
        </button>
      </div>

      <div className="stat-row">
        <StatCard label="Bénéficiaires" value={stats.total} accent="blue" />
        <StatCard label="Personnes physiques" value={stats.physiques} accent="green" />
        <StatCard label="Personnes morales" value={stats.morales} accent="violet" />
      </div>

      {notice && <div className="alert success">{notice}</div>}
      {error && <div className="alert error">{error}</div>}

      {showForm && (
        <form className="card form-grid" onSubmit={submit}>
          <div className="field">
            <label>Nom</label>
            <input
              value={form.nom}
              onChange={(e) => setForm({ ...form, nom: e.target.value })}
              placeholder="ZOUHARI"
              required
              minLength={2}
            />
          </div>
          <div className="field">
            <label>Prénom</label>
            <input
              value={form.prenom}
              onChange={(e) => setForm({ ...form, prenom: e.target.value })}
              placeholder="Dyae Errahmane"
              required
              minLength={2}
            />
          </div>
          <div className="field wide">
            <label>RIB (24 chiffres, clé modulo 97 vérifiée)</label>
            <input
              value={form.rib}
              onChange={(e) => setForm({ ...form, rib: e.target.value.replace(/\D/g, '') })}
              placeholder="011780000012345678901296"
              maxLength={24}
              required
            />
          </div>
          <div className="field">
            <label>Type de personne</label>
            <select
              value={form.typePersonne}
              onChange={(e) => setForm({ ...form, typePersonne: e.target.value })}
            >
              <option value="PHYSIQUE">Physique</option>
              <option value="MORALE">Morale</option>
            </select>
          </div>
          <div className="form-actions">
            <button className="btn primary" type="submit" disabled={submitting}>
              {submitting ? 'Enregistrement…' : 'Créer le bénéficiaire'}
            </button>
          </div>
        </form>
      )}

      <div className="card">
        <div className="card-head">
          <h3>Liste des bénéficiaires</h3>
          <div className="search">
            <input
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && load(query)}
              placeholder="Rechercher un nom, prénom ou RIB…"
            />
            <button className="btn ghost" onClick={() => load(query)}>
              Rechercher
            </button>
          </div>
        </div>

        {loading ? (
          <div className="empty">Chargement…</div>
        ) : beneficiaries.length === 0 ? (
          <div className="empty">Aucun bénéficiaire pour le moment.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Nom complet</th>
                  <th>RIB</th>
                  <th>Type</th>
                  <th>Créé le</th>
                  <th className="right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {beneficiaries.map((b) => (
                  <tr key={b.id}>
                    <td>
                      <strong>
                        {b.prenom} {b.nom}
                      </strong>
                      <small className="mono">{b.id}</small>
                    </td>
                    <td className="mono">{b.rib}</td>
                    <td>
                      <span className={`badge ${b.typePersonne === 'MORALE' ? 'violet' : 'blue'}`}>
                        {b.typePersonne}
                      </span>
                    </td>
                    <td>{new Date(b.createdAt).toLocaleDateString('fr-FR')}</td>
                    <td className="right actions">
                      <button className="btn mini" onClick={() => openHistory(b)}>
                        Historique
                      </button>
                      <button className="btn mini danger" onClick={() => remove(b)}>
                        Supprimer
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {history && (
        <div className="modal-backdrop" onClick={() => setHistory(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-head">
              <h3>Flux d’événements — {history.beneficiary.prenom} {history.beneficiary.nom}</h3>
              <button className="btn mini" onClick={() => setHistory(null)}>
                Fermer
              </button>
            </div>
            <p className="muted">
              Relecture de l’Event Store ({history.data.eventCount} événement(s)) : preuve du pattern
              Event Sourcing.
            </p>
            <ol className="timeline">
              {history.data.events.map((event) => (
                <li key={`${event.sequence}-${event.type}`}>
                  <span className="badge blue">#{event.sequence}</span>
                  <strong>{event.type}</strong>
                  <small>{new Date(event.timestamp).toLocaleString('fr-FR')}</small>
                </li>
              ))}
            </ol>
          </div>
        </div>
      )}
    </section>
  );
}

function StatCard({ label, value, accent }) {
  return (
    <div className={`stat-card ${accent}`}>
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}
