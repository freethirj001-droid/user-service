import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Register() {
  const { user, register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (user) return <Navigate to="/" replace />

  async function submit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      await register(form.name, form.email, form.password)
      navigate('/')
    } catch (err) {
      setError(err.response?.data?.error || err.response?.data?.password || 'Unable to register')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center p-6">
      <form onSubmit={submit} className="card w-full max-w-md p-8">
        <h2 className="font-display text-3xl">Open a ledger</h2>
        <p className="text-ink-700/70 mt-1">Free to start. Your data stays in your services.</p>
        {error && <p className="mt-4 text-sm text-red-700 bg-red-50 border border-red-100 rounded-lg px-3 py-2">{error}</p>}
        <label className="block mt-6 text-sm font-medium">Name</label>
        <input className="mt-1 w-full rounded-xl border border-parchment-200 px-3 py-2.5" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
        <label className="block mt-4 text-sm font-medium">Email</label>
        <input className="mt-1 w-full rounded-xl border border-parchment-200 px-3 py-2.5" type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
        <label className="block mt-4 text-sm font-medium">Password</label>
        <input className="mt-1 w-full rounded-xl border border-parchment-200 px-3 py-2.5" type="password" minLength={6} value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required />
        <button disabled={loading} className="mt-6 w-full bg-ink-900 text-white rounded-xl py-2.5 font-medium">
          {loading ? 'Creating…' : 'Create account'}
        </button>
        <p className="mt-4 text-sm text-center">Already have one? <Link className="text-copper-600 font-medium" to="/login">Sign in</Link></p>
      </form>
    </div>
  )
}
