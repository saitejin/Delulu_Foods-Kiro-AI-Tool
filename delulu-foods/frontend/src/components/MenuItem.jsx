import { useState } from 'react'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import './MenuItem.css'

const FOOD_TYPE_COLOR = {
  VEG:     { bg: '#eafaf1', color: '#2ecc71', dot: '#2ecc71', label: 'Veg' },
  NON_VEG: { bg: '#fdecea', color: '#e74c3c', dot: '#e74c3c', label: 'Non-Veg' },
  EGG:     { bg: '#fef9e7', color: '#f39c12', dot: '#f39c12', label: 'Egg' },
  VEGAN:   { bg: '#eafaf1', color: '#27ae60', dot: '#27ae60', label: 'Vegan' },
}

export default function MenuItem({ item, restaurantId }) {
  const { user } = useAuth()
  const { cart, addToCart, updateQty, removeItem } = useCart()
  const { addToast } = useToast()
  const [loading, setLoading] = useState(false)

  // Check if item is already in cart
  const cartItem = cart?.items?.find(i => i.menuItemId === item.id)
  const qty = cartItem?.quantity || 0

  const type = FOOD_TYPE_COLOR[item.foodType] || FOOD_TYPE_COLOR.VEG

  const handleAdd = async () => {
    if (!user) { addToast('Please login to add items', 'error'); return }
    setLoading(true)
    try {
      await addToCart(restaurantId, item.id, 1)
      addToast(`${item.name} added to cart!`, 'success')
    } catch (err) {
      addToast(err.response?.data?.message || 'Could not add item', 'error')
    } finally { setLoading(false) }
  }

  const handleIncrease = async () => {
    setLoading(true)
    try { await updateQty(item.id, qty + 1) }
    catch (err) { addToast(err.response?.data?.message || 'Error', 'error') }
    finally { setLoading(false) }
  }

  const handleDecrease = async () => {
    setLoading(true)
    try {
      if (qty === 1) await removeItem(item.id)
      else await updateQty(item.id, qty - 1)
    } catch { /* ignore */ }
    finally { setLoading(false) }
  }

  return (
    <div className={`menu-item ${!item.isAvailable ? 'unavailable' : ''}`}>
      {/* Left info */}
      <div className="mi-info">
        {/* Veg / Non-veg indicator */}
        <span className="mi-type-badge" style={{ background: type.bg, color: type.color }}>
          <span className="mi-dot" style={{ background: type.dot }} />
          {type.label}
        </span>

        {item.isBestseller && <span className="mi-bestseller">⭐ Bestseller</span>}

        <h4 className="mi-name">{item.name}</h4>

        <div className="mi-price">
          {item.discountedPrice ? (
            <>
              <span className="mi-effective">₹{item.discountedPrice}</span>
              <span className="mi-original">₹{item.price}</span>
            </>
          ) : (
            <span className="mi-effective">₹{item.price}</span>
          )}
        </div>

        {item.description && <p className="mi-desc">{item.description}</p>}

        {item.caloriesKcal && (
          <span className="mi-calories">{item.caloriesKcal} kcal</span>
        )}
      </div>

      {/* Right: image + add button */}
      <div className="mi-right">
        {item.imageUrl
          ? <img className="mi-img" src={item.imageUrl} alt={item.name} />
          : <div className="mi-img-placeholder">🍴</div>
        }

        {!item.isAvailable ? (
          <span className="mi-unavail-tag">Not available</span>
        ) : qty === 0 ? (
          <button className="mi-add-btn" onClick={handleAdd} disabled={loading}>
            {loading ? '...' : '+ ADD'}
          </button>
        ) : (
          <div className="mi-qty-ctrl">
            <button onClick={handleDecrease} disabled={loading}>−</button>
            <span>{qty}</span>
            <button onClick={handleIncrease} disabled={loading}>+</button>
          </div>
        )}
      </div>
    </div>
  )
}
