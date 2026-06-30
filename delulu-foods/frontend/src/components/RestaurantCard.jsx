import { Link } from 'react-router-dom'
import './RestaurantCard.css'

export default function RestaurantCard({ restaurant }) {
  const {
    id, name, cuisineType, rating, totalRatings,
    avgDeliveryTimeMinutes, minimumOrderValue, deliveryFee,
    logoUrl, isCurrentlyOpen, isVegOnly
  } = restaurant

  return (
    <Link to={`/restaurants/${id}`} className="restaurant-card card">
      {/* Cover image / logo */}
      <div className="rc-image">
        {logoUrl
          ? <img src={logoUrl} alt={name} />
          : <div className="rc-placeholder">🍽️</div>
        }
        {!isCurrentlyOpen && <div className="rc-closed-tag">Closed</div>}
        {isVegOnly && <div className="rc-veg-tag">🌿 Pure Veg</div>}
      </div>

      {/* Info */}
      <div className="rc-body">
        <div className="rc-header">
          <h3 className="rc-name">{name}</h3>
          <div className="rc-rating">
            <span className="stars">★</span> {rating?.toFixed(1)}
            <span className="rc-rating-count">({totalRatings})</span>
          </div>
        </div>

        <p className="rc-cuisine">{cuisineType}</p>

        <div className="rc-footer">
          <span>🕐 {avgDeliveryTimeMinutes} min</span>
          <span>·</span>
          <span>₹{minimumOrderValue} min</span>
          <span>·</span>
          <span>{deliveryFee === 0 ? '🎉 Free delivery' : `₹${deliveryFee} delivery`}</span>
        </div>
      </div>
    </Link>
  )
}
