import { FormEvent, useState } from 'react';
import { api } from '../services/api';
import { currentMonth, formatDate, formatMoney } from '../services/format';
import { useAsync } from '../hooks/useAsync';

export default function Expenses() {
  const [month, setMonth] = useState(currentMonth());
  const expenses = useAsync(() => api.expenses(month), [month]);
  const summary = useAsync(() => api.expenseSummary(month), [month]);
  const [amount, setAmount] = useState('');
  const [category, setCategory] = useState('');
  const [description, setDescription] = useState('');
  // Empty means "today" in the app timezone, resolved by the backend.
  const [date, setDate] = useState('');
  const [actionError, setActionError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!amount || saving) return;
    setSaving(true);
    try {
      await api.createExpense({
        amount: Number(amount),
        category: category || undefined,
        description: description || undefined,
        expenseDate: date || undefined,
      });
      setAmount('');
      setCategory('');
      setDescription('');
      setActionError(null);
      await Promise.all([expenses.reload(), summary.reload()]);
    } catch (err) {
      setActionError(err instanceof Error ? err.message : String(err));
    } finally {
      setSaving(false);
    }
  };

  const currency = summary.data?.currency ?? 'INR';
  const max = Math.max(1, ...(summary.data?.byCategory.map((c) => c.total) ?? [1]));

  return (
    <div className="page">
      <header className="page-header">
        <h1>Expenses</h1>
        <input type="month" value={month} onChange={(e) => setMonth(e.target.value || currentMonth())} />
      </header>

      <form className="card form-row" onSubmit={onSubmit}>
        <input type="number" step="0.01" min="0.01" placeholder="Amount" value={amount}
          onChange={(e) => setAmount(e.target.value)} />
        <input placeholder="Category (e.g. Food)" value={category} onChange={(e) => setCategory(e.target.value)} />
        <input placeholder="Description" value={description} onChange={(e) => setDescription(e.target.value)} />
        <input type="date" value={date} onChange={(e) => setDate(e.target.value)} />
        <button className="btn primary" type="submit" disabled={saving}>Add expense</button>
      </form>

      {actionError && <p className="error">{actionError}</p>}

      <div className="grid-2">
        <section className="card">
          <h2>Summary for {month}</h2>
          <p className="total">{formatMoney(summary.data?.total ?? 0, currency)}</p>
          <p className="muted">{summary.data?.count ?? 0} expense(s)</p>
          <div className="bars">
            {summary.data?.byCategory.map((c) => (
              <div key={c.category} className="bar-row">
                <span>{c.category}</span>
                <div className="bar"><div style={{ width: `${(c.total / max) * 100}%` }} /></div>
                <span className="muted">{formatMoney(c.total, currency)}</span>
              </div>
            ))}
          </div>
        </section>

        <section className="card">
          <h2>Transactions</h2>
          {expenses.data?.length === 0 && <p className="muted">No expenses this month.</p>}
          <ul className="list">
            {expenses.data?.map((x) => (
              <li key={x.id}>
                <div>
                  <strong>{x.category ?? 'Uncategorized'}</strong>
                  {x.description && <div className="muted small">{x.description}</div>}
                </div>
                <div className="row-actions">
                  <span className="muted">{formatDate(x.expenseDate)}</span>
                  <strong>{formatMoney(x.amount, currency)}</strong>
                </div>
              </li>
            ))}
          </ul>
        </section>
      </div>
    </div>
  );
}
