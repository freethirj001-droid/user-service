import { useEffect, useState } from 'react'
import api from '../lib/http'

const CATEGORIES = ['ALL', 'FOOD', 'TRAVEL', 'BILLS', 'SHOPPING', 'ENTERTAINMENT', 'HEALTH', 'EDUCATION', 'OTHER']

export default function Budgets() {
  const now = new Date()
  const [items, setItems] = useState([])
  const [form, setForm] = useState({
    category: 'ALL',
    amount: '',
    year: now.getFullYear(),
    month: now.getMonth() + 1,
    alertThresholdPercent: 80,
    currency: 'USD'
  })

  async function load() {
    const { data } = await api.get('/budgets', { params: { year: form.year, month: form.month } })
    setItems(data)
  }

  useEffect(() => { load().catch(() => {}) }, [])

  async function submit(e) {
    e.preventDefault()
    await api.post('/budgets', { ...form, amount: Number(form.amount) })
    setForm({ ...form, amount: '' })
    await load()
  }

  async function remove(id) {
    await api.delete(`/budgets/${id}`)
    await load()
  }

  return (
    <div>
      <h1 className="font-display text-4xl">Budget tracker</h1>
      <p className="text-ink-700/70 mt-1">Set a monthly cap. Alerts fire when spending crosses your threshold.</p>

      <form onSubmit={submit} className="card p-5 mt-6 grid md:grid-cols-6 gap-3">
        <select className="rounded-xl border border-parchment-200 px-3 py-2.5" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
          {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
        </select>
        <input className="rounded-xl border border-parchment-200 px-3 py-2.5" type="number" min="0.01" step="0.01" placeholder="Amount" value={form.amount} onChange={(e) => setForm({ ...form, amount: e.target.value })} required />
        <input className="rounded-xl border border-parchment-200 px-3 py-2.5" type="number" value={form.year} onChange={(e) => setForm({ ...form, year: Number(e.target.value) })} />
        <input className="rounded-xl border border-parchment-200 px-3 py-2.5" type="number" min="1" max="12" value={form.month} onChange={(e) => setForm({ ...form, month: Number(e.target.value) })} />
        <input className="rounded-xl border border-parchment-200 px-3 py-2.5" type="number" min="1" max="100" value={form.alertThresholdPercent} onChange={(e) => setForm({ ...form, alertThresholdPercent: Number(e.target.value) })} />
        <button className="bg-ink-900 text-white rounded-xl">Save budget</button>
      </form>

      <div className="grid md:grid-cols-2 gap-4 mt-6">
        {items.map((b) => (
          <div key={b.id} className="card p-5">
            <div className="flex justify-between">
              <div>
                <p className="text-xs uppercase tracking-wide text-copper-600">{b.category}</p>
                <p className="font-display text-2xl mt-1">{b.currency} {Number(b.amount).toFixed(2)}</p>
                <p className="text-sm text-ink-700/70">{b.month}/{b.year} · alert at {b.alertThresholdPercent}%</p>
              </div>
              <button onClick={() => remove(b.id)} className="text-sm text-red-700">Remove</button>
            </div>
            <div className="mt-4 h-2 rounded-full bg-parchment-200 overflow-hidden">
              <div className={`h-full ${b.status === 'EXCEEDED' ? 'bg-red-600' : b.status === 'WARNING' ? 'bg-copper-500' : 'bg-ink-800'}`} style={{ width: `${Math.min(b.usedPercent || 0, 100)}%` }} />
            </div>
            <p className="text-xs mt-2 text-ink-700/70">Status: {b.status} · {b.usedPercent || 0}% used</p>
          </div>
        ))}
        {items.length === 0 && <p className="text-sm text-ink-700/70">No budgets for this month.</p>}
      </div>
    </div>
  )
}
