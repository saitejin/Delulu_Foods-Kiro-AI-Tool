import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { orderAPI } from '../api/services'
import OrderStatusBadge from '../components/OrderStatusBadge'
import './Orders.css'

export default function Orders() {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  useEffect(() => { fetchOrders(0) }, [])

  const fetchOrders = async (p) => {
    setLoading(true)
    try {
      const res = await orderAPI.getMyOrders(p)
      const data = res.data.data
      setOrders(data.content || [])
      setTotalPages(data.totalPages || 1)
      setPage(p)
    } catch { setOrders([]) }
    finally { setLoading(false) }
  }

  if (loading) return <div className="page-loader"><div className="spinner" /></div>

  return (
    <div className="orders-page">
      <div className="container">
        <h1 className="page-title">My Orders</h1>

        {orders.length === 0 ? (
          <div className="empty-state">
            <div className="icon">🛍️</div>
            <h3>No orders yet</h3>
            <p>Your order history will appear here</p>
            <Link to="/restaurants" className="btn btn-primary" style={{ marginTop: 20 }}>
              Order Now
            </Link>
          </div>
        ) : (
          <div className="orders-list">
            {orders.map(order => (
              <Link key={order.id} to={`/orders/${order.id}`} className="order-card card">
                <div className="oc-header">
                  <div>
                    <div className="oc-restaurant">{order.restaurantName}</div>
                    <div className="oc-number">#{order.orderNumber}</div>
                  </div>
                  <OrderStatusBadge status={order.status} />
                </div>

                <div className="oc-items">
                  {order.orderItems?.slice(0, 3).map((item, i) => (
                    <span key={i} className="oc-item">
                      {item.itemName} ×{item.quantity}
                      {i < Math.min(order.orderItems.length, 3) - 1 ? ', ' : ''}
                    </span>
                  ))}
                  {order.orderItems?.length > 3 && (
                    <span className="oc-more">+{order.orderItems.length - 3} more</span>
                  )}
                </div>

                <div className="oc-footer">
                  <span className="oc-total">₹{order.finalAmount?.toFixed(2)}</span>
                  <span className="oc-date">
                    {new Date(order.createdAt).toLocaleDateString('en-IN', {
                      day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit'
                    })}
                  </span>
                  <span className="oc-detail-link">View Details →</span>
                </div>
              </Link>
            ))}
          </div>
        )}

        {totalPages > 1 && (
          <div className="pagination" style={{ marginTop: 32 }}>
            <button className="btn btn-ghost btn-sm" disabled={page === 0}
              onClick={() => fetchOrders(page - 1)}>← Prev</button>
            <span className="page-info">Page {page + 1} of {totalPages}</span>
            <button className="btn btn-ghost btn-sm" disabled={page >= totalPages - 1}
              onClick={() => fetchOrders(page + 1)}>Next →</button>
          </div>
        )}
      </div>
    </div>
  )
}
