import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { restaurantAPI } from '../../api/services'
import { useToast } from '../../context/ToastContext'
import './Chef.css'

export default function RegisterRestaurant() {
  const { addToast } = useToast()
  const navigate = useNavigate()
  const [saving, setSaving] = useState(false)
  const [form, setForm] = useState({
    name: '', description: '', cuisineType: '',
    addressLine: '', city: '', state: '', pincode: '',
    phone: '', email: '',
    avgDeliveryTimeMinutes: 30, minimumOrderValue: 149, deliveryFee: 30,
    isVegOnly: false, opensAt: '10:00', closesAt: '23:00'
  })

  const set = (key, val) => setForm(f => ({ ...f, [key]: val }))

  const handleSubmit = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      await restaurantAPI.register(form)
      addToast('Restaurant registered! Pending admin approval 🎉', 'success')
      navigate('/chef/restaurants')
    } catch (err) {
      addToast(err.response?.data?.message || 'Error registering restaurant', 'error')
    } finally { setSaving(false) }
  }

  return (
    <div className="register-restaurant-page">
      <div className="container">
        <h1 className="page-title">Register Your Restaurant</h1>
        <p style={{ color: 'var(--text-mid)', marginBottom: 28 }}>
          Fill in your restaurant details below. Our team will review and approve within 24 hours.
        </p>

        <form className="register-form" onSubmit={handleSubmit}>
          <div className="card" style={{ padding: 28, marginBottom: 20 }}>
            <h3 style={{ marginBottom: 20, fontSize: 16, fontWeight: 700 }}>Basic Information</h3>
            <div className="form-group">
              <label>Restaurant Name *</label>
              <input className="form-input" value={form.name} required onChange={e => set('name', e.target.value)} />
            </div>
            <div className="form-group">
              <label>Description</label>
              <textarea className="form-input" rows={3} value={form.description} onChange={e => set('description', e.target.value)} />
            </div>
            <div className="form-group">
              <label>Cuisine Type * (e.g. North Indian, Pizza, Chinese)</label>
              <input className="form-input" value={form.cuisineType} required onChange={e => set('cuisineType', e.target.value)} />
            </div>
            <label className="checkbox-label" style={{ marginBottom: 4 }}>
              <input type="checkbox" checked={form.isVegOnly} onChange={e => set('isVegOnly', e.target.checked)} />
              Pure Vegetarian Restaurant
            </label>
          </div>

          <div className="card" style={{ padding: 28, marginBottom: 20 }}>
            <h3 style={{ marginBottom: 20, fontSize: 16, fontWeight: 700 }}>Location & Contact</h3>
            <div className="form-group">
              <label>Address *</label>
              <input className="form-input" value={form.addressLine} required onChange={e => set('addressLine', e.target.value)} />
            </div>
            <div className="grid-2">
              <div className="form-group">
                <label>City *</label>
                <input className="form-input" value={form.city} required onChange={e => set('city', e.target.value)} />
              </div>
              <div className="form-group">
                <label>State *</label>
                <input className="form-input" value={form.state} required onChange={e => set('state', e.target.value)} />
              </div>
            </div>
            <div className="grid-2">
              <div className="form-group">
                <label>Pincode *</label>
                <input className="form-input" value={form.pincode} required onChange={e => set('pincode', e.target.value)} />
              </div>
              <div className="form-group">
                <label>Phone</label>
                <input className="form-input" value={form.phone} onChange={e => set('phone', e.target.value)} />
              </div>
            </div>
          </div>

          <div className="card" style={{ padding: 28, marginBottom: 20 }}>
            <h3 style={{ marginBottom: 20, fontSize: 16, fontWeight: 700 }}>Delivery & Timing</h3>
            <div className="grid-2">
              <div className="form-group">
                <label>Avg Delivery Time (minutes)</label>
                <input className="form-input" type="number" value={form.avgDeliveryTimeMinutes} onChange={e => set('avgDeliveryTimeMinutes', +e.target.value)} />
              </div>
              <div className="form-group">
                <label>Minimum Order (₹)</label>
                <input className="form-input" type="number" value={form.minimumOrderValue} onChange={e => set('minimumOrderValue', +e.target.value)} />
              </div>
              <div className="form-group">
                <label>Delivery Fee (₹)</label>
                <input className="form-input" type="number" value={form.deliveryFee} onChange={e => set('deliveryFee', +e.target.value)} />
              </div>
            </div>
            <div className="grid-2">
              <div className="form-group">
                <label>Opens At</label>
                <input className="form-input" type="time" value={form.opensAt} onChange={e => set('opensAt', e.target.value)} />
              </div>
              <div className="form-group">
                <label>Closes At</label>
                <input className="form-input" type="time" value={form.closesAt} onChange={e => set('closesAt', e.target.value)} />
              </div>
            </div>
          </div>

          <button className="btn btn-primary btn-lg" type="submit" disabled={saving}>
            {saving ? 'Registering...' : 'Register Restaurant'}
          </button>
        </form>
      </div>
    </div>
  )
}
