import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { restaurantAPI, orderAPI } from '../../api/services'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import OrderStatusBadge from '../../components/OrderStatusBadge'
import './Chef.css'

export default function ChefDashboard() {
  const { user } = useAuth()
  const { addToast } = useToast()
  const [restaurants, setRestaurants] = useState([])
  const [selectedRestaurant, setSelectedRestaurant] = useState(null)
  const [orders, setOrders] = useState([])
  const [statusFilter, setStatusFilter] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => { fetchMyRestaurants() }, [])
  useEffect(() => {
    if (selectedRestaurant) {
      fetchOrders()
      const interval = setInterval(fetchOrders, 15000)
      return () => clearInterval(interval)
    }
  }, [selectedRestaurant, statusFilter])

  const fetchMyRestaurants = async () => {
    try {
      const res = await restaurantAPI.getMyRestaurants()
      const list = res.data.data || []
      setRestaurants(list)
      if (list.length > 0) setSelectedRestaurant(list[0])
    } catch { addToast('Could not load restaurants', 'error') }
    finally { setLoading(false) }
  }

  const fetchOrders = async () => {
    if (!selectedRestaurant) return
    try {
      const res = await orderAPI.getRestaurantOrders(selectedRestaurant.id, statusFilter || undefined)
      setOrders(res.data.data?.content || [])
    } catch { setOrders([]) }
  }

  const handleToggleStatus = async (id) => {
    try {
      const res = await restaurantAPI.toggleStatus(id)
      const updated = res.data.data
      setRestaurants(prev => prev.map(r => r.id === id ? updated : r))
      if (selectedRestaurant?.id === id) setSelectedRestaurant(updated)
      addToast(`Restaurant is now ${updated.status === 'ACTIVE' ? 'Open' : 'Closed'}`, 'success')
    } catch (err) { addToast(err.response?.data?.message || 'Error', 'error') }
  }

  const handleUpdateOrderStatus = async (orderId, newStatus) => {
    try {
      await orderAPI.updateStatus(orderId, { status: newStatus })
      addToast(`Order status updated to ${newStatus}`, 'success')
      fetchOrders()
    } catch (err) { addToast(err.response?.data?.message || 'Error', 'error') }
  }

  const NEXT_STATUS = {
    CONFIRMED: 'PREPARING',
    PREPARING: 'READY_FOR_PICKUP',
  }

  if (loading) return <div className="page-loader"><div className="spinner" /></div>

  return (
    <div className="chef-page">
      <div className="container">
        <div className="chef-header">
          <h1 className="page-title">Chef Dashboard</h1>
          <Link to="/chef/restaurants/new" className="btn btn-primary">+ Register Restaurant</Link>
        </div>

        {restaurants.length === 0 ? (
          <div className="empty-state">
            <div className="icon">🍳</div>
            <h3>No restaurants yet</h3>
            <p>Register your restaurant to start receiving orders</p>
            <Link to="/chef/restaurants/new" className="btn btn-primary" style={{ marginTop: 20 }}>
              Register Restaurant
            </Link>
          </div>
        ) : (
          <>
            {/* Restaurant cards */}
            <div className="chef-restaurants">
              {restaurants.map(r => (
                <div
                  key={r.id}
                  className={`chef-restaurant-card card ${selectedRestaurant?.id === r.id ? 'selected' : ''}`}
                  onClick={() => setSelectedRestaurant(r)}
                >
                  <div className="crc-info">
                    <div className="crc-name">{r.name}</div>
                    <div className="crc-cuisine">{r.cuisineType}</div>
                    <div className="crc-meta">
                      <span>⭐ {r.rating?.toFixed(1)}</span>
                      <span>·</span>
                      <span>{r.city}</span>
                    </div>
                  </div>
                  <div className="crc-actions">
                    <span className={`status-pill ${r.status === 'ACTIVE' ? 'open' : r.status === 'PENDING_APPROVAL' ? 'pending' : 'closed'}`}>
                      {r.status === 'ACTIVE' ? '● Open'
                        : r.status === 'PENDING_APPROVAL' ? '⏳ Pending Approval'
                        : '● Closed'}
                    </span>
                    {(r.status === 'ACTIVE' || r.status === 'TEMPORARILY_CLOSED') && (
                      <button className="btn btn-ghost btn-sm" onClick={(e) => { e.stopPropagation(); handleToggleStatus(r.id) }}>
                        {r.status === 'ACTIVE' ? 'Close' : 'Open'}
                      </button>
                    )}
                    <Link
                      to={`/chef/restaurants/${r.id}/menu`}
                      className="btn btn-outline btn-sm"
                      onClick={e => e.stopPropagation()}
                    >
                      Manage Menu
                    </Link>
                  </div>
                </div>
              ))}
            </div>

            {/* Orders for selected restaurant */}
            {selectedRestaurant && (
              <div className="chef-orders-section">
                <div className="chef-orders-header">
                  <h2 className="chef-section-title">
                    Live Orders — {selectedRestaurant.name}
                  </h2>
                  <div className="order-filters">
                    {['', 'CONFIRMED', 'PREPARING', 'READY_FOR_PICKUP', 'DELIVERED', 'CANCELLED'].map(s => (
                      <button
                        key={s}
                        className={`filter-chip ${statusFilter === s ? 'active' : ''}`}
                        onClick={() => setStatusFilter(s)}
                      >
                        {s || 'All'}
                      </button>
                    ))}
                  </div>
                </div>

                {orders.length === 0 ? (
                  <div className="empty-state" style={{ padding: '40px 0' }}>
                    <div className="icon">📋</div>
                    <h3>No orders</h3>
                    <p>Orders will appear here in real-time</p>
                  </div>
                ) : (
                  <div className="chef-orders-list">
                    {orders.map(order => (
                      <div key={order.id} className="chef-order-card card">
                        <div className="co-header">
                          <div>
                            <span className="co-number">#{order.orderNumber}</span>
                            <span className="co-time">
                              {new Date(order.createdAt).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' })}
                            </span>
                          </div>
                          <OrderStatusBadge status={order.status} />
                        </div>

                        <div className="co-items">
                          {order.orderItems?.map((item, i) => (
                            <span key={i} className="co-item">
                              {item.itemName} ×{item.quantity}
                              {i < order.orderItems.length - 1 ? ', ' : ''}
                            </span>
                          ))}
                        </div>

                        {order.cookingInstructions && (
                          <div className="co-instructions">📝 {order.cookingInstructions}</div>
                        )}

                        <div className="co-footer">
                          <span className="co-total">₹{order.finalAmount?.toFixed(2)}</span>
                          <span className="co-payment">{order.paymentMethod}</span>
                          <span className="co-address">📍 {order.deliveryCity}</span>
                          {NEXT_STATUS[order.status] && (
                            <button
                              className="btn btn-primary btn-sm"
                              onClick={() => handleUpdateOrderStatus(order.id, NEXT_STATUS[order.status])}
                            >
                              Mark as {NEXT_STATUS[order.status]?.replace(/_/g, ' ')}
                            </button>
                          )}
                          {order.status === 'CONFIRMED' && (
                            <button
                              className="btn btn-danger btn-sm"
                              onClick={() => handleUpdateOrderStatus(order.id, 'CANCELLED')}
                            >
                              Cancel
                            </button>
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            )}
          </>
        )}
      </div>
    </div>
  )
}
