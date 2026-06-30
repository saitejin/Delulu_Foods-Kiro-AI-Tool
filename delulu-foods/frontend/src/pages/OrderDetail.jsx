import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { orderAPI, deliveryAPI, restaurantAPI } from '../api/services'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import OrderStatusBadge from '../components/OrderStatusBadge'
import './OrderDetail.css'

const TRACKING_STEPS = [
  'ORDER_PLACED','ORDER_CONFIRMED','PREPARING',
  'READY_FOR_PICKUP','ORDER_PICKED_UP','OUT_FOR_DELIVERY','DELIVERED'
]

export default function OrderDetail() {
  const { id } = useParams()
  const { user } = useAuth()
  const { addToast } = useToast()
  const navigate = useNavigate()

  const [order, setOrder] = useState(null)
  const [tracking, setTracking] = useState(null)
  const [loading, setLoading] = useState(true)
  const [cancelling, setCancelling] = useState(false)
  const [showReview, setShowReview] = useState(false)
  const [review, setReview] = useState({ rating: 5, reviewText: '' })
  const [submittingReview, setSubmittingReview] = useState(false)

  useEffect(() => {
    fetchOrder()
    const interval = setInterval(fetchTracking, 10000) // poll tracking every 10s
    return () => clearInterval(interval)
  }, [id])

  const fetchOrder = async () => {
    try {
      const res = await orderAPI.getOrderById(id)
      setOrder(res.data.data)
      fetchTracking()
    } catch { navigate('/orders') }
    finally { setLoading(false) }
  }

  const fetchTracking = async () => {
    try {
      const res = await deliveryAPI.getTracking(id)
      setTracking(res.data.data)
    } catch { /* tracking may not exist yet */ }
  }

  const handleCancel = async () => {
    if (!window.confirm('Cancel this order?')) return
    setCancelling(true)
    try {
      const res = await orderAPI.cancelOrder(id, 'Cancelled by customer')
      setOrder(res.data.data)
      addToast('Order cancelled. Refund will be processed.', 'info')
    } catch (err) {
      addToast(err.response?.data?.message || 'Cannot cancel at this stage', 'error')
    } finally { setCancelling(false) }
  }

  const handleReview = async (e) => {
    e.preventDefault()
    setSubmittingReview(true)
    try {
      await restaurantAPI.submitReview(order.restaurantId, { orderId: order.id, ...review })
      addToast('Review submitted! Thank you 🙏', 'success')
      setShowReview(false)
    } catch (err) {
      addToast(err.response?.data?.message || 'Could not submit review', 'error')
    } finally { setSubmittingReview(false) }
  }

  if (loading) return <div className="page-loader"><div className="spinner" /></div>
  if (!order) return null

  const canCancel = ['PENDING', 'CONFIRMED'].includes(order.status)
  const canReview = order.status === 'DELIVERED' && !order.isRated

  // Find current tracking step index
  const currentStepIdx = tracking
    ? TRACKING_STEPS.indexOf(tracking.trackingStatus)
    : (order.status === 'PENDING' ? 0 : -1)

  return (
    <div className="order-detail-page">
      <div className="container">
        <button className="btn btn-ghost btn-sm back-btn" onClick={() => navigate('/orders')}>
          ← Back to Orders
        </button>

        <div className="od-layout">
          {/* Left */}
          <div className="od-main">
            {/* Header */}
            <div className="card od-header-card">
              <div className="od-header-top">
                <div>
                  <h2 className="od-restaurant">{order.restaurantName}</h2>
                  <p className="od-number">Order #{order.orderNumber}</p>
                  <p className="od-date">
                    {new Date(order.createdAt).toLocaleString('en-IN')}
                  </p>
                </div>
                <OrderStatusBadge status={order.status} />
              </div>
            </div>

            {/* Live Tracking */}
            {tracking && (
              <div className="card od-tracking-card">
                <h3 className="od-section-title">📍 Live Tracking</h3>
                <div className="tracking-steps">
                  {TRACKING_STEPS.map((step, idx) => (
                    <div key={step} className={`tracking-step ${idx <= currentStepIdx ? 'done' : ''} ${idx === currentStepIdx ? 'current' : ''}`}>
                      <div className="ts-dot" />
                      {idx < TRACKING_STEPS.length - 1 && <div className="ts-line" />}
                      <div className="ts-label">{step.replace(/_/g, ' ')}</div>
                    </div>
                  ))}
                </div>
                {tracking.agentName && (
                  <div className="tracking-agent">
                    🏍️ <strong>{tracking.agentName}</strong> is delivering your order
                  </div>
                )}
                {order.estimatedDeliveryAt && order.status !== 'DELIVERED' && (
                  <p className="tracking-eta">
                    ⏰ Estimated delivery: {new Date(order.estimatedDeliveryAt).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' })}
                  </p>
                )}
              </div>
            )}

            {/* Order Items */}
            <div className="card od-items-card">
              <h3 className="od-section-title">🍽️ Order Items</h3>
              {order.orderItems?.map((item, i) => (
                <div key={i} className="od-item">
                  <div className="od-item-info">
                    <span className="od-item-name">{item.itemName}</span>
                    <span className="od-item-qty">×{item.quantity}</span>
                  </div>
                  <span className="od-item-total">₹{item.itemTotal?.toFixed(2)}</span>
                </div>
              ))}
              {order.cookingInstructions && (
                <div className="od-instructions">
                  📝 {order.cookingInstructions}
                </div>
              )}
            </div>

            {/* Review */}
            {canReview && (
              <div className="card od-review-card">
                {!showReview ? (
                  <div className="od-review-prompt">
                    <span>⭐ How was your order?</span>
                    <button className="btn btn-outline btn-sm" onClick={() => setShowReview(true)}>
                      Rate & Review
                    </button>
                  </div>
                ) : (
                  <form onSubmit={handleReview}>
                    <h3 className="od-section-title">Rate your order</h3>
                    <div className="star-picker">
                      {[1,2,3,4,5].map(n => (
                        <span
                          key={n}
                          className={`star ${n <= review.rating ? 'filled' : ''}`}
                          onClick={() => setReview({ ...review, rating: n })}
                        >★</span>
                      ))}
                    </div>
                    <textarea
                      className="form-input review-input"
                      rows={3}
                      placeholder="Write about your experience (optional)..."
                      value={review.reviewText}
                      onChange={e => setReview({ ...review, reviewText: e.target.value })}
                    />
                    <div style={{ display: 'flex', gap: 10 }}>
                      <button className="btn btn-primary" type="submit" disabled={submittingReview}>
                        {submittingReview ? 'Submitting...' : 'Submit Review'}
                      </button>
                      <button className="btn btn-ghost" type="button" onClick={() => setShowReview(false)}>Cancel</button>
                    </div>
                  </form>
                )}
              </div>
            )}

            {canCancel && (
              <button className="btn btn-danger" onClick={handleCancel} disabled={cancelling}
                style={{ marginTop: 8 }}>
                {cancelling ? 'Cancelling...' : 'Cancel Order'}
              </button>
            )}
          </div>

          {/* Right: Bill */}
          <div className="od-bill-col">
            <div className="card od-bill-card">
              <h3 className="od-section-title">💰 Bill Details</h3>
              <div className="bill-row"><span>Items Total</span><span>₹{order.itemsTotal?.toFixed(2)}</span></div>
              <div className="bill-row"><span>Delivery Fee</span><span>₹{order.deliveryFee?.toFixed(2)}</span></div>
              <div className="bill-row"><span>Platform Fee</span><span>₹{order.platformFee?.toFixed(2)}</span></div>
              <div className="bill-row"><span>GST</span><span>₹{order.taxAmount?.toFixed(2)}</span></div>
              {order.discountAmount > 0 && (
                <div className="bill-row discount"><span>Discount</span><span>−₹{order.discountAmount?.toFixed(2)}</span></div>
              )}
              <div className="bill-divider" />
              <div className="bill-total"><span>Total Paid</span><span>₹{order.finalAmount?.toFixed(2)}</span></div>

              <div className="payment-info">
                <span className="payment-method-badge">
                  {order.paymentMethod === 'COD' ? '💵 Cash on Delivery'
                    : order.paymentMethod === 'ONLINE' ? '📱 Online Payment'
                    : '👛 Wallet'}
                </span>
                <span className={`payment-status ${order.paymentStatus?.toLowerCase()}`}>
                  {order.paymentStatus}
                </span>
              </div>
            </div>

            <div className="card od-address-card">
              <h3 className="od-section-title">📍 Delivery Address</h3>
              <p className="od-address-text">
                {order.deliveryAddressLine}, {order.deliveryCity} - {order.deliveryPincode}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
