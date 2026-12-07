import { useEffect, useMemo, useState } from 'react';
import { api } from '../api.js';

const STATUS_LABELS = {
  PENDING: 'En attente',
  EXECUTED: 'Exécuté',
  REJECTED: 'Rejeté',
  CANCELED: 'Annulé',
};

const today = () => new Date().toISOString().slice(0, 10);

const EMPTY_FORM = {
  beneficiaryId: '',
  sourceRib: '011780000012345678901296',
  montant: '',
  description: '',
  date: today(),
  type: 'NORMAL',
};

export default function TransfersPage() {
  const [transfers, setTransfers] = useState([]);
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [stats, setStats] = useState({});
  const [status, setStatus] = useState('');
  const [form, setForm] = useState(EMPTY_FORM);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const load = async (filter = status) => {
    setLoading(true);
    setError('');
    try {
      const [transferList, beneficiaryList, statistics] = await Promise.all([
        api.transfers.list({ status: filter }),
        api.beneficiaries.list(),
        api.transfers.statistics(),
      ]);
      setTransfers(transferList);
      setBeneficiaries(beneficiaryList);
      setStats(statistics);
      if (!form.beneficiaryId && beneficiaryList.length > 0) {
        setForm((current) => ({ ...current, beneficiaryId: beneficiaryList[0].id }));
      }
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

  const beneficiaryName = useMemo(() => {
    const map = new Map(beneficiaries.map((b) => [b.id, `${b.prenom} ${b.nom}`]));
    return (id) => map.get(id) ?? id;
  }, [beneficiaries]);

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await api.transfers.create({ ...form, montant: Number(form.montant) });
      setForm({ ...EMPTY_FORM, beneficiaryId: form.beneficiaryId });
      setShowForm(false);
      setNotice('Virement créé à l’état PENDING (TransferCreatedEvent).');
      await load();
    } catch (e) {
      setError(e.message);
    } finally {
      setSubmitting(false);
    }
  };

  const transition = async (transfer, action) => {
    setError('');
    try {
      if (action === 'execute') await api.transfers.execute(transfer.id);
      if (action === 'cancel') await api.transfers.cancel(transfer.id);
      if (action === 'reject') {
        const motif = window.prompt('Motif du rejet :', 'Compte bénéficiaire bloqué');
        if (!motif) return;
        await api.transfers.reject(transfer.id, motif);
      }
      setNotice(`Transition ${action.toUpperCase()} appliquée au virement.`);
      await load();
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <section>
      <div className="page-head">
        <div>
          <h2>Virements</h2>
          <p>
            Règles métier : montant &gt; 100 DH, solde source vérifié, transitions d’état contrôlées
            par l’agrégat.
          </p>
        </div>
        <button className="btn primary" onClick={() => setShowForm((v) => !v)}>
          {showForm ? 'Fermer' : '+ Nouveau virement'}
        </button>
      </div>

      <div className="stat-row">
        <StatCard label="En attente" value={stats.PENDING ?? 0} accent="orange" />
        <StatCard label="Exécutés" value={stats.EXECUTED ?? 0} accent="green" />
        <StatCard label="Rejetés" value={stats.REJECTED ?? 0} accent="red" />
        <StatCard label="Annulés" value={stats.CANCELED ?? 0} accent="violet" />
      </div>

      {notice && <div className="alert success">{notice}</div>}
      {error && <div className="alert error">{error}</div>}

      {showForm && (
        <form className="card form-grid" onSubmit={submit}>
          <div className="field wide">
            <label>Bénéficiaire</label>
            <select
              value={form.beneficiaryId}
              onChange={(e) => setForm({ ...form, beneficiaryId: e.target.value })}
              required
            >
              <option value="" disabled>
                Sélectionner un bénéficiaire
              </option>
              {beneficiaries.map((b) => (
                <option key={b.id} value={b.id}>
                  {b.prenom} {b.nom} — {b.rib}
                </option>
              ))}
            </select>
          </div>
          <div className="field wide">
            <label>RIB du compte débité</label>
            <input
              value={form.sourceRib}
              onChange={(e) =>
                setForm({ ...form, sourceRib: e.target.value.replace(/\D/g, '') })
              }
              maxLength={24}
              required
            />
            <small className="muted">
              Comptes de test : 011… (solde 25 000 DH), 777… (solde 50 DH), 999… (inexistant).
            </small>
          </div>
          <div className="field">
            <label>Montant (DH)</label>
            <input
              type="number"
              min="100.01"
              step="0.01"
              value={form.montant}
              onChange={(e) => setForm({ ...form, montant: e.target.value })}
              placeholder="250.00"
              required
            />
          </div>
          <div className="field">
            <label>Date</label>
            <input
              type="date"
              value={form.date}
              onChange={(e) => setForm({ ...form, date: e.target.value })}
              required
            />
          </div>
          <div className="field">
            <label>Type</label>
            <select
              value={form.type}
              onChange={(e) => setForm({ ...form, type: e.target.value })}
            >
              <option value="NORMAL">Normal</option>
              <option value="INSTANTANE">Instantané</option>
            </select>
          </div>
          <div className="field wide">
            <label>Description</label>
            <input
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              placeholder="Paiement loyer"
              maxLength={255}
            />
          </div>
          <div className="form-actions">
            <button className="btn primary" type="submit" disabled={submitting || !beneficiaries.length}>
              {submitting ? 'Création…' : 'Créer le virement'}
            </button>
          </div>
        </form>
      )}

      <div className="card">
        <div className="card-head">
          <h3>Liste des virements</h3>
          <div className="filters">
            {['', 'PENDING', 'EXECUTED', 'REJECTED', 'CANCELED'].map((value) => (
              <button
                key={value || 'ALL'}
                className={`chip${status === value ? ' active' : ''}`}
                onClick={() => {
                  setStatus(value);
                  load(value);
                }}
              >
                {value ? STATUS_LABELS[value] : 'Tous'}
              </button>
            ))}
          </div>
        </div>

        {loading ? (
          <div className="empty">Chargement…</div>
        ) : transfers.length === 0 ? (
          <div className="empty">Aucun virement pour ce filtre.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Montant</th>
                  <th>Bénéficiaire</th>
                  <th>Type</th>
                  <th>État</th>
                  <th>Date</th>
                  <th className="right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {transfers.map((t) => (
                  <tr key={t.id}>
                    <td>
                      <strong>{Number(t.montant).toLocaleString('fr-FR')} DH</strong>
                      <small className="mono">{t.id}</small>
                    </td>
                    <td>
                      {beneficiaryName(t.beneficiaryId)}
                      <small className="mono">{t.sourceRib}</small>
                    </td>
                    <td>{t.type === 'INSTANTANE' ? 'Instantané' : 'Normal'}</td>
                    <td>
                      <span className={`badge ${t.status.toLowerCase()}`}>
                        {STATUS_LABELS[t.status] ?? t.status}
                      </span>
                      {t.motifRejet && <small className="muted">{t.motifRejet}</small>}
                    </td>
                    <td>{new Date(t.date).toLocaleDateString('fr-FR')}</td>
                    <td className="right actions">
                      {t.status === 'PENDING' && (
                        <>
                          <button className="btn mini success" onClick={() => transition(t, 'execute')}>
                            Exécuter
                          </button>
                          <button className="btn mini" onClick={() => transition(t, 'reject')}>
                            Rejeter
                          </button>
                          <button className="btn mini danger" onClick={() => transition(t, 'cancel')}>
                            Annuler
                          </button>
                        </>
                      )}
                      {t.status !== 'PENDING' && <span className="muted">État terminal</span>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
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
