import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { Bell, LayoutDashboard, LogOut, PiggyBank, Receipt, UserRound, Wallet } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { useEffect, useState } from 'react'
import api from '../lib/http'

const links = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/expenses', label: 'Expenses', icon: Receipt },
  { to: '/budgets', label: 'Budgets', icon: PiggyBank },
  { to: '/notifications', label: 'Alerts', icon: Bell },
  { to: '/profile', label: 'Profile', icon: UserRound }
]

export default function Layout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [unread, setUnread] = useState(0)

  useEffect(() => {
    api.get('/notifications/unread-count')
      .then((res) => setUnread(res.data.count || 0))
      .catch(() => setUnread(0))
  }, [])

  return (
    <div className="min-h-screen flex">
      <aside className="w-64 bg-ink-950 text-parchment-50 hidden md:flex flex-col">
        <div className="px-6 py-7 border-b border-white/10">
          <div className="flex items-center gap-3">
            <div className="h-10 w-10 rounded-xl bg-copper-500 grid place-items-center">
              <Wallet size={20} />
            </div>
            <div>
              <p className="font-display text-xl leading-none">Ledgerly</p>
              <p className="text-xs text-parchment-200/80 mt-1">Expense & Budget OS</p>
            </div>
          </div>
        </div>
        <nav className="flex-1 p-4 space-y-1">
          {links.map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              end={to === '/'}
              className={({ isActive }) =>
                `flex items-center justify-between gap-3 px-3 py-2.5 rounded-xl text-sm ${
                  isActive ? 'bg-white/10 text-white' : 'text-parchment-200 hover:bg-white/5'
                }`
              }
            >
              <span className="flex items-center gap-3">
                <Icon size={18} />
                {label}
              </span>
              {label === 'Alerts' && unread > 0 && (
                <span className="text-[11px] bg-copper-500 text-white rounded-full px-2 py-0.5">{unread}</span>
              )}
            </NavLink>
          ))}
        </nav>
        <div className="p-4 border-t border-white/10">
          <p className="text-sm font-medium truncate">{user?.name}</p>
          <p className="text-xs text-parchment-200/70 truncate">{user?.email}</p>
          <button
            onClick={() => { logout(); navigate('/login') }}
            className="mt-3 flex items-center gap-2 text-sm text-copper-400 hover:text-copper-500"
          >
            <LogOut size={16} /> Sign out
          </button>
        </div>
      </aside>
      <div className="flex-1 flex flex-col min-w-0">
        <header className="md:hidden flex items-center justify-between px-4 py-3 bg-ink-950 text-white">
          <span className="font-display text-lg">Ledgerly</span>
          <button onClick={() => { logout(); navigate('/login') }}>Sign out</button>
        </header>
        <main className="flex-1 p-4 md:p-8">
          <div className="md:hidden flex gap-2 overflow-x-auto mb-4">
            {links.map(({ to, label }) => (
              <NavLink key={to} to={to} end={to === '/'} className="px-3 py-1.5 rounded-full bg-white text-sm whitespace-nowrap border border-parchment-200">
                {label}
              </NavLink>
            ))}
          </div>
          <Outlet />
        </main>
      </div>
    </div>
  )
}
