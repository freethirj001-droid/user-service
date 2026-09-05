import { useEffect, useState } from 'react'
import api from '../lib/http'
import { Area, AreaChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { ArrowDownRight, ArrowUpRight, Download } from 'lucide-react'

const COLORS = ['#163027', '#c4894a', '#2a5646', '#8b5e34', '#4f7464', '#d4a574', '#1d3f33', '#efe6d4']

export default function Dashboard() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/analytics/dashboard')
      .then((res) => setData(res.data))
      .catch(() => setError('Analytics unavailable. Add expenses to see charts.'))
  }, [])

  const pieData = Object.entries(data?.byCategory || {}).map(([name, value]) => ({ name, value: Number(value) }))
  const up = Number(data?.changePercent || 0) >= 0

  async function exportCsv() {
    const token = localStorage.getItem('token')
    const res = await fetch('/api/analytics/export', { headers: { Authorization: `Bearer ${token}` } })
    const blob = await res.blob()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = 'expenses.csv'
    a.click()
    URL.revokeObjectURL(url)
  }

  return (
    <div>
      <div className="flex items-end justify-between gap-4 flex-wrap">
        <div>
          <p className="text-sm uppercase tracking-[0.2em] text-copper-600">Overview</p>
          <h1 className="font-display text-4xl mt-1">This month’s pulse</h1>
        </div>
        <button onClick={exportCsv} className="flex items-center gap-2 bg-ink-900 text-white px-4 py-2 rounded-xl text-sm">
          <Download size={16} /> Export CSV
        </button>
      </div>

      {error && <p className="mt-4 text-sm text-ink-700">{error}</p>}

      <div className="grid md:grid-cols-3 gap-4 mt-6">
        <div className="card p-5">
          <p className="text-sm text-ink-700/70">Spent this month</p>
          <p className="font-display text-4xl mt-2">${Number(data?.thisMonthTotal || 0).toFixed(2)}</p>
        </div>
        <div className="card p-5">
          <p className="text-sm text-ink-700/70">Last month</p>
          <p className="font-display text-4xl mt-2">${Number(data?.lastMonthTotal || 0).toFixed(2)}</p>
        </div>
        <div className="card p-5">
          <p className="text-sm text-ink-700/70">Change</p>
          <p className={`font-display text-4xl mt-2 flex items-center gap-2 ${up ? 'text-red-700' : 'text-emerald-700'}`}>
            {up ? <ArrowUpRight /> : <ArrowDownRight />}
            {Math.abs(Number(data?.changePercent || 0)).toFixed(1)}%
          </p>
        </div>
      </div>

      <div className="grid lg:grid-cols-5 gap-4 mt-4">
        <div className="card p-5 lg:col-span-3 h-80">
          <h2 className="font-medium mb-3">Six-month trend</h2>
          <ResponsiveContainer width="100%" height="90%">
            <AreaChart data={data?.monthlyTrend || []}>
              <defs>
                <linearGradient id="spend" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#c4894a" stopOpacity={0.4} />
                  <stop offset="95%" stopColor="#c4894a" stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2d3b5" />
              <XAxis dataKey="label" tick={{ fontSize: 12 }} />
              <YAxis tick={{ fontSize: 12 }} />
              <Tooltip />
              <Area type="monotone" dataKey="total" stroke="#163027" fill="url(#spend)" />
            </AreaChart>
          </ResponsiveContainer>
        </div>
        <div className="card p-5 lg:col-span-2 h-80">
          <h2 className="font-medium mb-3">By category</h2>
          {pieData.length === 0 ? (
            <p className="text-sm text-ink-700/70">No spending this month yet.</p>
          ) : (
            <ResponsiveContainer width="100%" height="90%">
              <PieChart>
                <Pie data={pieData} dataKey="value" nameKey="name" innerRadius={50} outerRadius={80}>
                  {pieData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>

      <div className="card p-5 mt-4">
        <h2 className="font-medium mb-3">Recent expenses</h2>
        <div className="divide-y divide-parchment-200">
          {(data?.recent || []).length === 0 && <p className="text-sm text-ink-700/70">Nothing recorded yet.</p>}
          {(data?.recent || []).map((item, i) => (
            <div key={i} className="py-3 flex items-center justify-between">
              <div>
                <p className="font-medium">{item.description}</p>
                <p className="text-xs text-ink-700/70">{item.category} · {item.date}</p>
              </div>
              <p className="font-medium">${Number(item.amount).toFixed(2)}</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
