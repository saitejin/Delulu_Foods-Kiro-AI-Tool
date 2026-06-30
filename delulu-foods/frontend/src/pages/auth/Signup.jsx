import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { authAPI } from '../../api/services'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import './Auth.css'

const ROLES = [
  { value: 'CUSTOMER', label: '🛒 Customer', desc: 'Order food from restaurants' },
  { value: 'CHEF',     label: '👨‍🍳 Chef',     desc: 'Register & manage your restaurant' },
  { value: 'RIDER',    label: '🏍️ Rider',    desc: 'Deliver orders and earn' },
]

export default function Signup() {
  const { login } = useAuth()
  const { addToast } = useToast()
  const navigate = useNavigate()

  const [form, setForm] = useState({ email: '', password: '', role: 'CUSTOMER' })
  const [errors, setErrors] = useState({})
  const [loading, setLoading] = useState(false)

  const validate = () => {
    const e = {}
    if (!form.email) e.email = 'Email is required'
    else if (!/\S+@\S+\.\S+/.test(form.email)) e.email = 'Enter a valid email'
    if (!form.password) e.password = 'Password is required'
    else if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&]).{8,}$/.test(form.password))
      e.password = 'Min 8 chars with uppercase, lowercase, number & special char (@$!%*?&)'
    setErrors(e)
    return !Object.keys(e).length
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!validate()) return
    setLoading(true)
    try {
      const res = await authAPI.signup(form)
      const d = res.data.data
      login({ accountId: d.accountId, email: d.email, role: d.role }, d.accessToken, d.refreshToken)
      addToast('Account created! Welcome to Delulu Foods 🎉', 'success')
      if      (d.role === 'CHEF')  navigate('/chef/restaurants')
      else if (d.role === 'RIDER') navigate('/rider')
      else navigate('/profile/setup')
    } catch (err) {
      const msg = err.response?.data?.message || 'Signup failed.'
      addToast(msg, 'error')
      if (err.response?.status === 409) setErrors({ email: 'Email already registered' })
    } finally { setLoading(false) }
  }

  return (
    <div className="auth-page">
      <div className="auth-card card">
        <div className="auth-brand">🍔 Delulu Foods</div>
        <h2 className="auth-title">Create account</h2>
        <p className="auth-subtitle">Join millions of food lovers</p>

        {/* Role picker */}
        <div className="role-selector">
          {ROLES.map(r => (
            <div
              key={r.value}
              className={`role-option ${form.role === r.value ? 'active' : ''}`}
              onClick={() => setForm({ ...form, role: r.value })}
            >
              <div className="role-label">{r.label}</div>
              <div className="role-desc">{r.desc}</div>
            </div>
          ))}
        </div>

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
              type="password" placeholder="Min 8 chars: Aa1@..."
              value={form.password}
              onChange={e => setForm({ ...form, password: e.target.value })}
            />
            {errors.password && <span className="field-error">{errors.password}</span>}
          </div>

          <button className="btn btn-primary auth-submit" type="submit" disabled={loading}>
            {loading ? 'Creating account...' : 'Create Account →'}
          </button>
        </form>

        <p className="auth-switch">
          Already have an account? <Link to="/login">Login</Link>
        </p>
      </div>
    </div>
  )
}
