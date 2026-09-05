import { useEffect, useState } from 'react'
import api from '../lib/http'

export default function Notifications() {
  const [items, setItems] = useState([])

  async function load() {
    const { data } = await api.get('/notifications')
    setItems(data)
  }

  useEffect(() => { load().catch(() => {}) }, [])

  async function markAll() {
    await api.post('/notifications/read-all')
    await load()
  }

  async function markOne(id) {
    await api.patch(`/notifications/${id}/read`)
    await load()
  }

  return (
    <div>
      <div className="flex items-center justify-between">
        <div>
          <h1 className="font-display text-4xl">Alerts</h1>
          <p className="text-ink-700/70 mt-1">In-app notifications from the budget service.</p>
        </div>
        <button onClick={markAll} className="text-sm bg-white border border-parchment-200 rounded-xl px-4 py-2">Mark all read</button>
      </div>
      <div className="mt-6 space-y-3">
        {items.length === 0 && <p className="card p-6 text-sm">No alerts yet. Exceed a budget to generate one.</p>}
        {items.map((n) => (
          <button key={n.id} onClick={() => !n.read && markOne(n.id)} className={`card p-5 w-full text-left ${n.read ? 'opacity-60' : ''}`}>
            <p className="text-xs uppercase tracking-wide text-copper-600">{n.type}</p>
            <p className="font-medium mt-1">{n.title}</p>
            <p className="text-sm text-ink-700/80 mt-1">{n.message}</p>
          </button>
        ))}
      </div>
    </div>
  )
}
