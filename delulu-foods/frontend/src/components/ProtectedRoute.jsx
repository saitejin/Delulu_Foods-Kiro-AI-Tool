import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

/**
 * Wraps a route to require authentication.
 * If `role` prop is given, also checks the user's role.
 *
 * Usage:
 *   <ProtectedRoute />               → any logged-in user
 *   <ProtectedRoute role="CHEF" />   → only CHEFs
 *   <ProtectedRoute role="ADMIN" />  → only ADMINs
 */
export default function ProtectedRoute({ children, role }) {
  const { user, loading } = useAuth()

  if (loading) return <div className="page-loader"><div className="spinner" /></div>

  if (!user) return <Navigate to="/login" replace />

  if (role && user.role !== role) return <Navigate to="/" replace />

  return children
}
