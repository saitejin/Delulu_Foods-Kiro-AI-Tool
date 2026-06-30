import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { orderAPI, userAPI, couponAPI } from '../api/services'
import './Cart.css'

export default function Cart() {
  const { cart, updateQty, removeItem, clearCart, fetchCart } = useCart()
  const { user } = useAuth()
  const { addToast } = useToast()
  const navigate = useNavigate()

  const [addresses, setAddresses] = useState([])
  const [selectedAddress, setSelectedAddress] = useState(null)
  const [paymentMethod, setPaymentMethod] = useState('COD')
  const [couponCode, setCouponCode] = useState('')
  const [couponDiscount, setCouponDiscount] = useState(0)
  const [couponApplied, setCouponApplied] = useState(false)
  const [instructions, setInstructions] = useState('')
  const [step, setStep] = useState(1)   // 1=cart, 2=checkout
  const [placing, setPlacing] = useState(false)

  const proceedToCheckout = async () => {
    try {
      const res = await userAPI.getAddresses()
      setAddresses(res.data.data || [])
      const def = res.data.data?.find(a => a.isDefault) || res.data.data?.[0]
      if (def) setSelectedAddress(def)
    } catch { addToast('Could not load addresses', 'error'); return }
    setStep(2)
  }

  const applyCoupon = async () => {
    if (!couponCode.trim()) return
    try {
      const params = new URLSearchParams({
        code: couponCode,
        subtotal: cart.subtotal,
        deliveryFee: cart.deliveryFee,
        restaurantId: cart.restaurantId
      })
      const res = await couponAPI.validate(params.toString())
      setCouponDiscount(res.data.data.discountAmount)
      setCouponApplied(true)
      addToast(`Coupon applied! ₹${res.data.data.discountAmount} off 🎉`, 'success')
    } catch (err) {
      addToast(err.response?.data?.message || 'Invalid coupon', 'error')
      setCouponDiscount(0); setCouponApplied(false)
    }
  }

  const placeOrder = async () => {
    if (!selectedAddress) { addToast('Please select a delivery address', 'error'); return }
    setPlacing(true)
    try {
      const params = new URLSearchParams({
        addressLine: selectedAddress.addressLine1,
        city: selectedAddress.city,
        pincode: selectedAddress.pincode,
        lat: selectedAddress.latitude || '',
        lng: selectedAddress.longitude || ''
      })
      const body = {
        deliveryAddressId: selectedAddress.id,
        paymentMethod,
        cookingInstructions: instructions,
        couponCode: couponApplied ? couponCode : undefined
      }
      const res = await orderAPI.placeOrder(params.toString(), body)
      await fetchCart()
      addToast("Order placed! We're hungry to serve you 🍔", 'success')
      navigate(`/orders/${res.data.data.id}`)
    } catch (err) {
      addToast(err.response?.data?.message || 'Could not place order', 'error')
    } finally { setPlacing(false) }
  }

  const finalTotal = cart ? (cart.totalAmount - couponDiscount) : 0

  if (!cart || !cart.items || cart.items.length === 0) {
    return (
      <div className="container">
        <div className="empty-state" style={{ paddingTop: 80 }}>
          <div className="icon">🛒</div>
          <h3>Your cart is empty</h3>
          <p>Add items from a restaurant to get started</p>
          <button className="btn btn-primary" style={{ marginTop: 20 }} onClick={() => navigate('/restaurants')}>
            Browse Restaurants
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="cart-page">
      <div className="container cart-layout">
        {/* Left: items */}
        <div className="cart-items-col">
          <div className="cart-restaurant-header">
            <h2 className="page-title" style={{ margin: 0 }}>Your Cart</h2>
            <span className="cart-restaurant-name">📍 {cart.restaurantName}</span>
          </div>

          {step === 1 && (
            <div className="card cart-items-card">
              {cart.items.map(item => (
                <div key={item.cartItemId} className="cart-item">
                  {item.imageUrl
                    ? <img className="ci-img" src={item.imageUrl} alt={item.itemName} />
                    : <div className="ci-img ci-img-placeholder">🍴</div>
                  }
                  <div className="ci-info">
                    <div className="ci-name">{item.itemName}</div>
                    <div className="ci-price">₹{item.effectivePrice}</div>
                  </div>
                  <div className="ci-qty-ctrl">
                    <button onClick={() => updateQty(item.menuItemId, item.quantity - 1)}>−</button>
                    <span>{item.quantity}</span>
                    <button onClick={() => updateQty(item.menuItemId, item.quantity + 1)}>+</button>
                  </div>
                  <div className="ci-total">₹{item.itemTotal?.toFixed(2)}</div>
                  <button className="ci-remove" onClick={() => removeItem(item.menuItemId)}>✕</button>
                </div>
              ))}

              <div className="cart-instructions">
                <label>Cooking instructions (optional)</label>
                <textarea
                  className="form-input"
                  rows={2}
                  placeholder="E.g. Extra spicy, no onions..."
                  value={instructions}
                  onChange={e => setInstructions(e.target.value)}
                />
              </div>
            </div>
          )}

          {step === 2 && (
            <div className="card checkout-card">
              <h3 className="checkout-section-title">📍 Delivery Address</h3>
              {addresses.length === 0 ? (
                <p className="text-mid">No saved addresses. <a href="/profile">Add one →</a></p>
              ) : (
                <div className="address-list">
                  {addresses.map(addr => (
                    <div
                      key={addr.id}
                      className={`address-option ${selectedAddress?.id === addr.id ? 'active' : ''}`}
                      onClick={() => setSelectedAddress(addr)}
                    >
                      <div className="addr-label">{addr.addressLabel}</div>
                      <div className="addr-text">{addr.addressLine1}, {addr.city} - {addr.pincode}</div>
                    </div>
                  ))}
                </div>
              )}

              <div className="divider" />

              <h3 className="checkout-section-title">💳 Payment Method</h3>
              <div className="payment-options">
                {[
                  { value: 'COD',    label: '💵 Cash on Delivery' },
                  { value: 'ONLINE', label: '📱 Online Payment' },
                  { value: 'WALLET', label: '👛 Delulu Wallet' },
                ].map(p => (
                  <div
                    key={p.value}
                    className={`payment-option ${paymentMethod === p.value ? 'active' : ''}`}
                    onClick={() => setPaymentMethod(p.value)}
                  >
                    {p.label}
                  </div>
                ))}
              </div>

              <div className="divider" />

              <h3 className="checkout-section-title">🎟️ Apply Coupon</h3>
              <div className="coupon-row">
                <input
                  className="form-input"
                  placeholder="Enter coupon code"
                  value={couponCode}
                  onChange={e => { setCouponCode(e.target.value.toUpperCase()); setCouponApplied(false); setCouponDiscount(0) }}
                  disabled={couponApplied}
                />
                <button className="btn btn-outline" onClick={applyCoupon} disabled={couponApplied}>
                  {couponApplied ? '✓ Applied' : 'Apply'}
                </button>
              </div>
              {couponApplied && (
                <p className="coupon-success">✅ Saved ₹{couponDiscount} with {couponCode}</p>
              )}
            </div>
          )}
        </div>

        {/* Right: Bill summary */}
        <div className="cart-summary-col">
          <div className="card cart-summary">
            <h3 className="summary-title">Bill Summary</h3>
            <div className="summary-row"><span>Items Total</span><span>₹{cart.subtotal?.toFixed(2)}</span></div>
            <div className="summary-row"><span>Delivery Fee</span><span>₹{cart.deliveryFee?.toFixed(2)}</span></div>
            <div className="summary-row"><span>Platform Fee</span><span>₹{cart.platformFee?.toFixed(2)}</span></div>
            <div className="summary-row"><span>GST (5%)</span><span>₹{cart.taxAmount?.toFixed(2)}</span></div>
            {couponDiscount > 0 && (
              <div className="summary-row discount"><span>Discount ({couponCode})</span><span>−₹{couponDiscount}</span></div>
            )}
            <div className="summary-divider" />
            <div className="summary-total">
              <span>Total</span>
              <span>₹{finalTotal.toFixed(2)}</span>
            </div>

            {step === 1 ? (
              <button className="btn btn-primary btn-lg summary-btn" onClick={proceedToCheckout}>
                Proceed to Checkout →
              </button>
            ) : (
              <>
                <button
                  className="btn btn-primary btn-lg summary-btn"
                  onClick={placeOrder}
                  disabled={placing}
                >
                  {placing ? 'Placing Order...' : `Place Order · ₹${finalTotal.toFixed(2)}`}
                </button>
                <button className="btn btn-ghost btn-sm summary-back" onClick={() => setStep(1)}>
                  ← Back to Cart
                </button>
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
