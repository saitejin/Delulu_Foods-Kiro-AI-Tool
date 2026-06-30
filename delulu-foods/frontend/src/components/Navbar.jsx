import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { authAPI } from '../api/services'
import { useToast } from '../context/ToastContext'
import './Navbar.css'

export default function Navbar() {
  const { user, logout } = useAuth()
  const { cartCount } = useCart()
  const { addToast } = useToast()
  const navigate = useNavigate()
  const { pathname } = useLocation()

  const active = (path) => pathname === path || pathname.startsWith(path + '/')

  const handleLogout = async () => {
    try { await authAPI.logout() } catch { /* ignore */ }
    logout()
    addToast('Logged out. See you soon! 👋', 'info')
    navigate('/')
  }

  return (
    <nav className="navbar">
      <div className="container navbar-inner">

        {/* Brand */}
        <Link to="/" className="navbar-brand">
          🍔 <span>Delulu</span> Foods
        </Link>

        {/* Links */}
        <div className="navbar-links">
          {!user ? (
            <>
              <Link to="/restaurants" className={`nav-link ${active('/restaurants') ? 'active' : ''}`}>
                Restaurants
              </Link>
              <Link to="/login"  className="nav-link">Login</Link>
              <Link to="/signup" className="btn btn-primary btn-sm">Get Started</Link>
            </>
          ) : (
            <>
              {/* CUSTOMER links */}
              {user.role === 'CUSTOMER' && (
                <>
                  <Link to="/restaurants" className={`nav-link ${active('/restaurants') ? 'active' : ''}`}>
                    Explore
                  </Link>
                  <Link to="/orders" className={`nav-link ${active('/orders') ? 'active' : ''}`}>
                    Orders
                  </Link>
                  <Link to="/cart" className={`nav-link cart-link ${active('/cart') ? 'active' : ''}`}>
                    🛒
                    {cartCount > 0 && <span className="cart-badge">{cartCount}</span>}
                  </Link>
                </>
              )}

              {/* CHEF links */}
              {user.role === 'CHEF' && (
                <>
                  <Link to="/chef/restaurants" className={`nav-link ${active('/chef') ? 'active' : ''}`}>
                    Dashboard
                  </Link>
                  <Link to="/chef/restaurants/new" className="btn btn-outline btn-sm">
                    + Restaurant
                  </Link>
                </>
              )}

              {/* RIDER links */}
              {user.role === 'RIDER' && (
                <Link to="/rider" className="nav-link">My Deliveries</Link>
              )}

              {/* ADMIN links */}
              {user.role === 'ADMIN' && (
                <Link to="/admin" className="nav-link">Admin</Link>
              )}

              {/* User menu - all roles */}
              <div className="navbar-user">
                <Link to="/profile" className={`nav-link ${active('/profile') ? 'active' : ''}`}>
                  <div className="user-avatar">
                    {user.email?.charAt(0).toUpperCase()}
                  </div>
                </Link>
                <button className="btn btn-ghost btn-sm" onClick={handleLogout}>
                  Logout
                </button>
              </div>
            </>
          )}
        </div>
      </div>
    </nav>
  )
}
