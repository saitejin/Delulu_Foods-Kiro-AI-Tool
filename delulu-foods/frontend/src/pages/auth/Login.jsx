import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { authAPI } from '../../api/services'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import './Auth.css'

export default function Login() {
  const { login } = useAuth()
  const { addToast } = useToast()
  const navigate = useNavigate()

  const [form, setForm] = useState({ email: '', password: '' })
  const [errors, setErrors] = useState({})
  const [loading, setLoading] = useState(false)

  const validate = () => {
    const e = {}
    if (!form.email)    e.email    = 'Email is required'
    else if (!/\S+@\S+\.\S+/.test(form.email)) e.email = 'Enter a valid email'
    if (!form.password) e.password = 'Password is required'
    setErrors(e)
    return !Object.keys(e).length
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!validate()) return
    setLoading(true)
    try {
      const res = await authAPI.login(form)
      const d = res.data.data
      login({ accountId: d.accountId, email: d.email, role: d.role }, d.accessToken, d.refreshToken)
      addToast("Welcome back! Let's eat 🍔", 'success')
      if      (d.role === 'CHEF')  navigate('/chef/restaurants')
      else if (d.role === 'ADMIN') navigate('/admin')
      else if (d.role === 'RIDER') navigate('/rider')
      else navigate('/restaurants')
    } catch (err) {
      const msg = err.response?.data?.message || 'Login failed. Check your credentials.'
      addToast(msg, 'error')
      if (err.response?.status === 401) {
        setErrors({ password: 'Invalid email or password' })
      }
    } finally { setLoading(false) }
  }

  return (
    <div className="auth-page">
      <div className="auth-card card">
        <div className="auth-brand">🍔 Delulu Foods</div>
        <h2 className="auth-title">Welcome back!</h2>
        <p className="auth-subtitle">Login to continue ordering</p>

        <form onSubmit={handleSubmit} noValidate>
          <div className="form-group">
            <label>Email Address</label>
            <input
              className={`form-input ${errors.email ? 'error' : ''}`}
              type="email" placeholder="you@example.com"
              value={form.email}
              onChange={e => setForm({ ...form, email: e.target.value })}
            />
            {errors.email && <span className="field-error">{errors.email}</span>}
          </div>

          <div className="form-group">
            <label>Password</label>
            <input
              className={`form-input ${errors.password ? 'error' : ''}`}
              type="password" placeholder="Your password"
              value={form.password}
              onChange={e => setForm({ ...form, password: e.target.value })}
            />
            {errors.password && <span className="field-error">{errors.password}</span>}
          </div>

          <div className="auth-forgot">
            <Link to="/forgot-password">Forgot password?</Link>
          </div>

          <button className="btn btn-primary auth-submit" type="submit" disabled={loading}>
            {loading ? 'Signing in...' : 'Login →'}
          </button>
        </form>

        <p className="auth-switch">
          Don't have an account? <Link to="/signup">Sign up free</Link>
        </p>
      </div>
    </div>
  )
}
