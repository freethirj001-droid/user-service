import { useEffect, useState } from 'react'
import api from '../lib/http'
import { useAuth } from '../context/AuthContext'

export default function Profile() {
  const { user } = useAuth()
  const [form, setForm] = useState({ name: user?.name || '', currency: user?.currency || 'USD' })
  const [saved, setSaved] = useState(false)

  useEffect(() => {
    api.get('/users/me').then((res) => setForm({ name: res.data.name, currency: res.data.currency || 'USD' }))
  }, [])

  async function submit(e) {
    e.preventDefault()
    const { data } = await api.put('/users/me', form)
    const next = { ...user, name: data.name, currency: data.currency }
    localStorage.setItem('user', JSON.stringify(next))
    setSaved(true)
    setTimeout(() => setSaved(false), 2000)
  }

  return (
    <div className="max-w-xl">
      <h1 className="font-display text-4xl">Profile</h1>
      <form onSubmit={submit} className="card p-6 mt-6 space-y-4">
        <div>
          <label className="text-sm font-medium">Name</label>
          <input className="mt-1 w-full rounded-xl border border-parchment-200 px-3 py-2.5" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
        </div>
        <div>
          <label className="text-sm font-medium">Preferred currency</label>
          <input className="mt-1 w-full rounded-xl border border-parchment-200 px-3 py-2.5" value={form.currency} onChange={(e) => setForm({ ...form, currency: e.target.value })} />
        </div>
        <p className="text-sm text-ink-700/70">Role: {user?.role} · Email cannot be changed here.</p>
        <button className="bg-ink-900 text-white rounded-xl px-4 py-2.5">{saved ? 'Saved' : 'Update profile'}</button>
      </form>
    </div>
  )
}
