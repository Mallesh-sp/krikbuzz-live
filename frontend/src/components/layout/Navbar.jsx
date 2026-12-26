import { Link, NavLink, useNavigate } from 'react-router-dom';
import { Moon, Sun, Radio, ShieldCheck, User, LogOut, Menu, X } from 'lucide-react';
import { useState } from 'react';
import { useTheme } from '../../context/ThemeContext';
import { useAuth } from '../../context/AuthContext';
import { useConnectionStatus } from '../../context/ConnectionContext';

export default function Navbar() {
  const { theme, toggleTheme } = useTheme();
  const { user, isAuthenticated, logout } = useAuth();
  const { status: connectionStatus } = useConnectionStatus();
  const navigate = useNavigate();
  const [mobileOpen, setMobileOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const statusBadge = {
    CONNECTED: { dot: 'bg-emerald-500', text: 'Live WS' },
    RECONNECTING: { dot: 'bg-amber-500 animate-pulse', text: 'Reconnecting' },
    OFFLINE: { dot: 'bg-red-500', text: 'Offline' },
  }[connectionStatus] || { dot: 'bg-emerald-500', text: 'Live WS' };

  const navLinkClass = ({ isActive }) =>
    `px-3 py-1.5 rounded-lg text-sm font-medium transition ${
      isActive
        ? 'bg-pitch-600 text-white'
        : 'text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800'
    }`;

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200 dark:border-slate-800 bg-white/90 dark:bg-slate-900/90 backdrop-blur">
      <div className="max-w-7xl mx-auto px-4 h-16 flex items-center justify-between gap-4">
        <div className="flex items-center gap-6">
          <Link to="/" className="flex items-center gap-2 font-bold text-lg tracking-tight">
            <span className="w-8 h-8 rounded-lg bg-pitch-600 text-white flex items-center justify-center">
              <Radio className="w-4 h-4" />
            </span>
            <span>
              Krikbuzz <span className="text-pitch-600 dark:text-pitch-500">Live</span>
            </span>
          </Link>

          <nav className="hidden md:flex items-center gap-1">
            <NavLink to="/" className={navLinkClass}>Home</NavLink>
            <NavLink to="/match/demo" className={navLinkClass}>Live Match</NavLink>
            {user?.role === 'ADMIN' && (
              <NavLink to="/admin" className={navLinkClass}>Admin</NavLink>
            )}
            {isAuthenticated && (
              <NavLink to="/profile" className={navLinkClass}>Profile</NavLink>
            )}
          </nav>
        </div>

        <div className="flex items-center gap-2.5">
          <span
            title="WebSocket Connection Status"
            className="hidden sm:inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-medium bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300"
          >
            <span className={`w-2 h-2 rounded-full ${statusBadge.dot}`} />
            {statusBadge.text}
          </span>

          <button
            onClick={toggleTheme}
            aria-label="Toggle dark mode"
            className="p-2 rounded-lg border border-slate-200 dark:border-slate-700 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
          >
            {theme === 'dark' ? <Sun className="w-4 h-4 text-amber-400" /> : <Moon className="w-4 h-4 text-slate-700" />}
          </button>

          {isAuthenticated ? (
            <div className="hidden md:flex items-center gap-2">
              <Link
                to="/profile"
                className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-slate-100 dark:bg-slate-800 text-xs font-semibold"
              >
                {user.role === 'ADMIN' ? <ShieldCheck className="w-3.5 h-3.5 text-pitch-600" /> : <User className="w-3.5 h-3.5 text-pitch-600" />}
                <span>{user.username}</span>
              </Link>
              <button
                onClick={handleLogout}
                className="p-2 rounded-lg text-slate-500 hover:text-red-600 hover:bg-red-50 dark:hover:bg-red-950/40 transition"
                title="Sign out"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          ) : (
            <div className="hidden md:flex items-center gap-2">
              <Link
                to="/login"
                className="px-3 py-1.5 rounded-lg text-sm font-medium text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                Login
              </Link>
              <Link
                to="/register"
                className="px-3 py-1.5 rounded-lg text-sm font-semibold bg-pitch-600 text-white hover:bg-pitch-700 transition"
              >
                Register
              </Link>
            </div>
          )}

          <button
            onClick={() => setMobileOpen((o) => !o)}
            className="md:hidden p-2 rounded-lg border border-slate-200 dark:border-slate-700"
            aria-label="Toggle menu"
          >
            {mobileOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>
        </div>
      </div>

      {mobileOpen && (
        <div className="md:hidden border-t border-slate-200 dark:border-slate-800 px-4 py-3 space-y-2 bg-white dark:bg-slate-900">
          <div className="flex flex-col gap-1">
            <NavLink to="/" onClick={() => setMobileOpen(false)} className={navLinkClass}>Home</NavLink>
            <NavLink to="/match/demo" onClick={() => setMobileOpen(false)} className={navLinkClass}>Live Match</NavLink>
            {user?.role === 'ADMIN' && (
              <NavLink to="/admin" onClick={() => setMobileOpen(false)} className={navLinkClass}>Admin</NavLink>
            )}
            {isAuthenticated && (
              <NavLink to="/profile" onClick={() => setMobileOpen(false)} className={navLinkClass}>Profile</NavLink>
            )}
          </div>
          <div className="pt-2 border-t border-slate-200 dark:border-slate-800 flex items-center justify-between">
            {isAuthenticated ? (
              <>
                <span className="text-xs font-semibold">{user.username} ({user.role})</span>
                <button onClick={handleLogout} className="text-xs font-semibold text-red-600">Logout</button>
              </>
            ) : (
              <div className="flex gap-2 w-full">
                <Link to="/login" onClick={() => setMobileOpen(false)} className="flex-1 text-center py-2 rounded-lg border border-slate-300 dark:border-slate-700 text-sm">Login</Link>
                <Link to="/register" onClick={() => setMobileOpen(false)} className="flex-1 text-center py-2 rounded-lg bg-pitch-600 text-white text-sm font-semibold">Register</Link>
              </div>
            )}
          </div>
        </div>
      )}
    </header>
  );
}
