import { useState, useEffect } from 'react'
import { userAPI, authAPI } from '../api/services'
import { useToast } from '../context/ToastContext'
import './Profile.css'

export default function Profile() {
  const { addToast } = useToast()
  const [profile, setProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [activeTab, setActiveTab] = useState('profile')
  const [form, setForm] = useState({ firstName: '', lastName: '', phone: '', gender: '' })
  const [pwForm, setPwForm] = useState({ currentPassword: '', newPassword: '' })
  const [showAddAddr, setShowAddAddr] = useState(false)
  const [addrForm, setAddrForm] = useState({
    addressLabel: 'Home', addressLine1: '', city: '',
    state: '', pincode: '', isDefault: false
  })

  useEffect(() => { fetchProfile() }, [])

  const fetchProfile = async () => {
    try {
      const res = await userAPI.getProfile()
      const p = res.data.data
      setProfile(p)
      setForm({ firstName: p.firstName, lastName: p.lastName, phone: p.phone || '', gender: p.gender || '' })
    } catch {
      // Profile doesn't exist yet — show create form
    } finally { setLoading(false) }
  }

  const handleSaveProfile = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      if (profile) {
        await userAPI.updateProfile(form)
        addToast('Profile updated!', 'success')
      } else {
        await userAPI.createProfile(form)
        addToast('Profile created!', 'success')
      }
      fetchProfile()
    } catch (err) {
      addToast(err.response?.data?.message || 'Error saving profile', 'error')
    } finally { setSaving(false) }
  }

  const handleChangePassword = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      await authAPI.changePassword(pwForm)
      addToast('Password changed successfully!', 'success')
      setPwForm({ currentPassword: '', newPassword: '' })
    } catch (err) {
      addToast(err.response?.data?.message || 'Error changing password', 'error')
    } finally { setSaving(false) }
  }

  const handleAddAddress = async (e) => {
    e.preventDefault()
    try {
      await userAPI.addAddress(addrForm)
      addToast('Address added!', 'success')
      setShowAddAddr(false)
      setAddrForm({ addressLabel: 'Home', addressLine1: '', city: '', state: '', pincode: '', isDefault: false })
      fetchProfile()
    } catch (err) {
      addToast(err.response?.data?.message || 'Error adding address', 'error')
    }
  }

  const handleDeleteAddress = async (id) => {
    if (!window.confirm('Delete this address?')) return
    try {
      await userAPI.deleteAddress(id)
      addToast('Address removed.', 'info')
      fetchProfile()
    } catch { addToast('Error deleting address', 'error') }
  }

  if (loading) return <div className="page-loader"><div className="spinner" /></div>

  return (
    <div className="profile-page">
      <div className="container profile-layout">
        {/* Sidebar */}
        <aside className="profile-sidebar card">
          <div className="profile-avatar">
            {profile?.firstName?.charAt(0).toUpperCase() || '?'}
          </div>
          <div className="profile-user-name">{profile?.fullName || 'Complete your profile'}</div>
          <div className="profile-email">{profile?.email}</div>
          <div className="profile-meta">
            <span>💰 Wallet: ₹{profile?.walletBalance?.toFixed(2) || '0.00'}</span>
            <span>⭐ Points: {profile?.loyaltyPoints || 0}</span>
          </div>
          <nav className="profile-nav">
            {[
              { key: 'profile',   label: '👤 My Profile' },
              { key: 'addresses', label: '📍 Addresses' },
              { key: 'password',  label: '🔒 Password' },
            ].map(t => (
              <button
                key={t.key}
                className={`profile-nav-item ${activeTab === t.key ? 'active' : ''}`}
                onClick={() => setActiveTab(t.key)}
              >
                {t.label}
              </button>
            ))}
          </nav>
        </aside>

        {/* Main */}
        <main className="profile-main card">
          {/* Profile Tab */}
          {activeTab === 'profile' && (
            <form onSubmit={handleSaveProfile}>
              <h2 className="profile-section-title">My Profile</h2>
              <div className="grid-2">
                <div className="form-group">
                  <label>First Name</label>
                  <input className="form-input" value={form.firstName}
                    onChange={e => setForm({ ...form, firstName: e.target.value })} required />
                </div>
                <div className="form-group">
                  <label>Last Name</label>
                  <input className="form-input" value={form.lastName}
                    onChange={e => setForm({ ...form, lastName: e.target.value })} required />
                </div>
              </div>
              <div className="form-group">
                <label>Phone Number</label>
                <input className="form-input" value={form.phone} placeholder="10-digit mobile number"
                  onChange={e => setForm({ ...form, phone: e.target.value })} />
              </div>
              <div className="form-group">
                <label>Gender</label>
                <select className="form-input" value={form.gender}
                  onChange={e => setForm({ ...form, gender: e.target.value })}>
                  <option value="">Prefer not to say</option>
                  <option value="MALE">Male</option>
                  <option value="FEMALE">Female</option>
                  <option value="OTHER">Other</option>
                </select>
              </div>
              <button className="btn btn-primary" type="submit" disabled={saving}>
                {saving ? 'Saving...' : 'Save Profile'}
              </button>
            </form>
          )}

          {/* Addresses Tab */}
          {activeTab === 'addresses' && (
            <div>
              <div className="profile-section-header">
                <h2 className="profile-section-title">Saved Addresses</h2>
                <button className="btn btn-outline btn-sm" onClick={() => setShowAddAddr(!showAddAddr)}>
                  {showAddAddr ? 'Cancel' : '+ Add Address'}
                </button>
              </div>

              {showAddAddr && (
                <form className="add-addr-form card" onSubmit={handleAddAddress}>
                  <div className="grid-2">
                    <div className="form-group">
                      <label>Label</label>
                      <select className="form-input" value={addrForm.addressLabel}
                        onChange={e => setAddrForm({ ...addrForm, addressLabel: e.target.value })}>
                        <option>Home</option><option>Work</option><option>Other</option>
                      </select>
                    </div>
                    <div className="form-group">
                      <label>Pincode</label>
                      <input className="form-input" value={addrForm.pincode} required
                        onChange={e => setAddrForm({ ...addrForm, pincode: e.target.value })} />
                    </div>
                  </div>
                  <div className="form-group">
                    <label>Address Line 1</label>
                    <input className="form-input" value={addrForm.addressLine1} required
                      onChange={e => setAddrForm({ ...addrForm, addressLine1: e.target.value })} />
                  </div>
                  <div className="grid-2">
                    <div className="form-group">
                      <label>City</label>
                      <input className="form-input" value={addrForm.city} required
                        onChange={e => setAddrForm({ ...addrForm, city: e.target.value })} />
                    </div>
                    <div className="form-group">
                      <label>State</label>
                      <input className="form-input" value={addrForm.state} required
                        onChange={e => setAddrForm({ ...addrForm, state: e.target.value })} />
                    </div>
                  </div>
                  <label className="checkbox-label">
                    <input type="checkbox" checked={addrForm.isDefault}
                      onChange={e => setAddrForm({ ...addrForm, isDefault: e.target.checked })} />
                    Set as default address
                  </label>
                  <button className="btn btn-primary" type="submit" style={{ marginTop: 16 }}>Save Address</button>
                </form>
              )}

              {profile?.savedAddresses?.length === 0 ? (
                <div className="empty-state" style={{ padding: '40px 0' }}>
                  <div className="icon">📍</div>
                  <h3>No addresses saved</h3>
                  <p>Add your delivery addresses for faster checkout</p>
                </div>
              ) : (
                <div className="addresses-list">
                  {profile?.savedAddresses?.map(addr => (
                    <div key={addr.id} className={`addr-card ${addr.isDefault ? 'default' : ''}`}>
                      <div className="addr-info">
                        <span className="addr-label-badge">{addr.addressLabel}</span>
                        {addr.isDefault && <span className="default-badge">Default</span>}
                        <p className="addr-full">
                          {addr.addressLine1}, {addr.city}, {addr.state} - {addr.pincode}
                        </p>
                      </div>
                      <button className="btn btn-ghost btn-sm" onClick={() => handleDeleteAddress(addr.id)}>Delete</button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Password Tab */}
          {activeTab === 'password' && (
            <form onSubmit={handleChangePassword}>
              <h2 className="profile-section-title">Change Password</h2>
              <div className="form-group">
                <label>Current Password</label>
                <input className="form-input" type="password"
                  value={pwForm.currentPassword}
                  onChange={e => setPwForm({ ...pwForm, currentPassword: e.target.value })} required />
              </div>
              <div className="form-group">
                <label>New Password</label>
                <input className="form-input" type="password"
                  placeholder="Min 8 chars, with uppercase, number & special char"
                  value={pwForm.newPassword}
                  onChange={e => setPwForm({ ...pwForm, newPassword: e.target.value })} required />
              </div>
              <button className="btn btn-primary" type="submit" disabled={saving}>
                {saving ? 'Changing...' : 'Change Password'}
              </button>
            </form>
          )}
        </main>
      </div>
    </div>
  )
}
