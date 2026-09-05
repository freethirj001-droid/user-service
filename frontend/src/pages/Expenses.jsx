import { useEffect, useState } from 'react'
import api from '../lib/http'
import { Plus, Trash2 } from 'lucide-react'

const CATEGORIES = ['FOOD', 'TRAVEL', 'BILLS', 'SHOPPING', 'ENTERTAINMENT', 'HEALTH', 'EDUCATION', 'OTHER']

const empty = {
  amount: '',
  category: 'FOOD',
  description: '',
  tags: '',
  expenseDate: new Date().toISOString().slice(0, 10),
  currency: 'USD'
}

export default function Expenses() {
  const [items, setItems] = useState([])
  const [form, setForm] = useState(empty)
  const [error, setError] = useState('')

  async function load() {
    const { data } = await api.get('/expenses')
    setItems(data)
  }

  useEffect(() => { load().catch(() => setError('Could not load expenses')) }, [])

  async function submit(e) {
    e.preventDefault()
    setError('')
    try {
      await api.post('/expenses', {
        ...form,
        amount: Number(form.amount),
        tags: form.tags.split(',').map((t) => t.trim()).filter(Boolean)
      })
      setForm(empty)
      await load()
    } catch (err) {
      setError('Could not save expense')
    }
  }

  async function remove(id) {
    await api.delete(`/expenses/${id}`)
    await load()
  }

  return (
    <div className="grid lg:grid-cols-5 gap-6">
      <div className="lg:col-span-2 card p-6">
        <h1 className="font-display text-3xl">Add expense</h1>
        <p className="text-sm text-ink-700/70 mt-1">Every entry is stored in the expense service database.</p>
        {error && <p className="mt-3 text-sm text-red-700">{error}</p>}
        <form onSubmit={submit} className="mt-5 space-y-3">
          <input className="w-full rounded-xl border border-parchment-200 px-3 py-2.5" placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} required />
          <div className="grid grid-cols-2 gap-3">
            <input className="rounded-xl border border-parchment-200 px-3 py-2.5" type="number" min="0.01" step="0.01" placeholder="Amount" value={form.amount} onChange={(e) => setForm({ ...form, amount: e.target.value })} required />
            <input className="rounded-xl border border-parchment-200 px-3 py-2.5" value={form.currency} onChange={(e) => setForm({ ...form, currency: e.target.value })} />
          </div>
          <select className="w-full rounded-xl border border-parchment-200 px-3 py-2.5" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
            {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
          </select>
          <input className="w-full rounded-xl border border-parchment-200 px-3 py-2.5" type="date" value={form.expenseDate} onChange={(e) => setForm({ ...form, expenseDate: e.target.value })} required />
          <input className="w-full rounded-xl border border-parchment-200 px-3 py-2.5" placeholder="Tags, comma separated" value={form.tags} onChange={(e) => setForm({ ...form, tags: e.target.value })} />
          <button className="w-full bg-copper-500 hover:bg-copper-600 text-white rounded-xl py-2.5 flex items-center justify-center gap-2">
            <Plus size={16} /> Save expense
          </button>
        </form>
      </div>
      <div className="lg:col-span-3 card p-6">
        <h2 className="font-medium mb-4">History</h2>
        <div className="space-y-3">
          {items.length === 0 && <p className="text-sm text-ink-700/70">No expenses yet.</p>}
          {items.map((item) => (
            <div key={item.id} className="flex items-start justify-between gap-3 rounded-xl border border-parchment-200 p-3">
              <div>
                <p className="font-medium">{item.description}</p>
                <p className="text-xs text-ink-700/70">{item.category} · {item.expenseDate} {(item.tags || []).join(', ')}</p>
              </div>
              <div className="flex items-center gap-3">
                <p className="font-medium">{item.currency} {Number(item.amount).toFixed(2)}</p>
                <button onClick={() => remove(item.id)} className="text-red-700"><Trash2 size={16} /></button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
