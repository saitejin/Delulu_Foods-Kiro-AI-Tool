import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { restaurantAPI } from '../api/services'
import MenuItem from '../components/MenuItem'
import { useCart } from '../context/CartContext'
import './RestaurantDetail.css'

export default function RestaurantDetail() {
  const { id } = useParams()
  const { cart, cartCount } = useCart()
  const [restaurant, setRestaurant] = useState(null)
  const [loading, setLoading] = useState(true)
  const [activeCategory, setActiveCategory] = useState(null)

  useEffect(() => {
    const fetch = async () => {
      try {
        const res = await restaurantAPI.getById(id)
        const data = res.data.data
        setRestaurant(data)
        if (data.menuCategories?.length > 0) {
          setActiveCategory(data.menuCategories[0].id)
        }
      } catch { /* handle */ }
      finally { setLoading(false) }
    }
    fetch()
  }, [id])

  if (loading) return <div className="page-loader"><div className="spinner" /></div>
  if (!restaurant) return <div className="container"><p>Restaurant not found.</p></div>

  const categories = restaurant.menuCategories || []

  return (
    <div className="restaurant-detail">
      {/* Cover */}
      <div className="rd-cover">
        {restaurant.coverImageUrl
          ? <img src={restaurant.coverImageUrl} alt={restaurant.name} />
          : <div className="rd-cover-placeholder">🍽️</div>
        }
        <div className="rd-cover-overlay" />
        <div className="rd-cover-info container">
          {restaurant.logoUrl && <img className="rd-logo" src={restaurant.logoUrl} alt="" />}
          <div>
            <h1 className="rd-name">{restaurant.name}</h1>
            <p className="rd-cuisine">{restaurant.cuisineType}</p>
          </div>
        </div>
      </div>

      {/* Info bar */}
      <div className="rd-info-bar">
        <div className="container rd-info-inner">
          <div className="rd-info-item">
            <span className="stars">★</span>
            <strong>{restaurant.rating?.toFixed(1)}</strong>
            <span>({restaurant.totalRatings} ratings)</span>
          </div>
          <div className="rd-divider" />
          <div className="rd-info-item">🕐 {restaurant.avgDeliveryTimeMinutes} min</div>
          <div className="rd-divider" />
          <div className="rd-info-item">₹{restaurant.minimumOrderValue} min order</div>
          <div className="rd-divider" />
          <div className="rd-info-item">
            {restaurant.deliveryFee === 0
              ? '🎉 Free delivery'
              : `₹${restaurant.deliveryFee} delivery`}
          </div>
          <div className="rd-divider" />
          <div className={`rd-status ${restaurant.isCurrentlyOpen ? 'open' : 'closed'}`}>
            {restaurant.isCurrentlyOpen ? '● Open Now' : '● Closed'}
          </div>
        </div>
      </div>

      {/* Body */}
      <div className="container rd-body">
        {/* Sidebar: Category nav */}
        <aside className="rd-category-nav">
          {categories.map(c => (
            <button
              key={c.id}
              className={`cat-nav-item ${activeCategory === c.id ? 'active' : ''}`}
              onClick={() => {
                setActiveCategory(c.id)
                document.getElementById(`cat-${c.id}`)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
              }}
            >
              {c.name}
              <span className="cat-count">{c.items?.length || 0}</span>
            </button>
          ))}
        </aside>

        {/* Menu */}
        <main className="rd-menu">
          {categories.length === 0 ? (
            <div className="empty-state">
              <div className="icon">🍽️</div>
              <h3>Menu not available yet</h3>
              <p>This restaurant hasn't added their menu yet.</p>
            </div>
          ) : (
            categories.map(cat => (
              <section key={cat.id} id={`cat-${cat.id}`} className="menu-category">
                <h2 className="menu-cat-title">{cat.name}</h2>
                {cat.description && <p className="menu-cat-desc">{cat.description}</p>}
                <div>
                  {cat.items?.map(item => (
                    <MenuItem key={item.id} item={item} restaurantId={restaurant.id} />
                  ))}
                </div>
              </section>
            ))
          )}
        </main>
      </div>

      {/* Sticky cart bar */}
      {cartCount > 0 && cart?.restaurantId?.toString() === id && (
        <div className="cart-sticky-bar">
          <div className="container csb-inner">
            <div className="csb-info">
              <span className="csb-count">{cartCount} item{cartCount > 1 ? 's' : ''}</span>
              <span className="csb-name">{cart.restaurantName}</span>
            </div>
            <div className="csb-total">₹{cart.totalAmount?.toFixed(2)}</div>
            <a href="/cart" className="btn btn-primary csb-btn">View Cart →</a>
          </div>
        </div>
      )}
    </div>
  )
}
