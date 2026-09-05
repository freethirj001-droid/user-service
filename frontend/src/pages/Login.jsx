import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { Wallet } from 'lucide-react'

export default function Login() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (user) return <Navigate to="/" replace />

  async function submit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      await login(form.email, form.password)
      navigate('/')
    } catch (err) {
      setError(err.response?.data?.error || 'Unable to sign in')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen grid lg:grid-cols-2">
      <section className="hidden lg:flex flex-col justify-between bg-ink-950 text-parchment-50 p-12">
        <div className="flex items-center gap-3">
          <div className="h-11 w-11 rounded-xl bg-copper-500 grid place-items-center"><Wallet /></div>
          <span className="font-display text-2xl">Ledgerly</span>
        </div>
        <div>
          <h1 className="font-display text-5xl leading-tight">Know where every dollar actually goes.</h1>
          <p className="mt-5 text-parchment-200 max-w-md">Track expenses, set monthly budgets, and get alerts before you overspend — built as a real microservices system.</p>
        </div>
        <p className="text-sm text-parchment-200/70">Java · Spring Boot · PostgreSQL · React</p>
      </section>
      <section className="flex items-center justify-center p-6">
        <form onSubmit={submit} className="card w-full max-w-md p-8">
          <h2 className="font-display text-3xl">Welcome back</h2>
          <p className="text-ink-700/70 mt-1">Sign in to your ledger</p>
          {error && <p className="mt-4 text-sm text-red-700 bg-red-50 border border-red-100 rounded-lg px-3 py-2">{error}</p>}
          <label className="block mt-6 text-sm font-medium">Email</label>
          <input className="mt-1 w-full rounded-xl border border-parchment-200 px-3 py-2.5" type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
          <label className="block mt-4 text-sm font-medium">Password</label>
          <input className="mt-1 w-full rounded-xl border border-parchment-200 px-3 py-2.5" type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required />
          <button disabled={loading} className="mt-6 w-full bg-ink-900 text-white rounded-xl py-2.5 font-medium hover:bg-ink-800 disabled:opacity-60">
            {loading ? 'Signing in…' : 'Sign in'}
          </button>
          <p className="mt-4 text-sm text-center">New here? <Link className="text-copper-600 font-medium" to="/register">Create an account</Link></p>
        </form>
      </section>
    </div>
  )
}
