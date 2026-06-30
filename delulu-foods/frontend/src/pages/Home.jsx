import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import './Home.css'

const FOOD_CATEGORIES = [
  { emoji: '🍕', name: 'Pizza',      city: 'Bangalore' },
  { emoji: '🍔', name: 'Burgers',    city: 'Bangalore' },
  { emoji: '🍜', name: 'Noodles',    city: 'Bangalore' },
  { emoji: '🍣', name: 'Sushi',      city: 'Bangalore' },
  { emoji: '🌮', name: 'Tacos',      city: 'Bangalore' },
  { emoji: '🍛', name: 'Biryani',    city: 'Bangalore' },
  { emoji: '🥗', name: 'Salads',     city: 'Bangalore' },
  { emoji: '🍩', name: 'Desserts',   city: 'Bangalore' },
  { emoji: '🥪', name: 'Sandwiches', city: 'Bangalore' },
  { emoji: '🍱', name: 'Thali',      city: 'Bangalore' },
  { emoji: '🧆', name: 'Snacks',     city: 'Bangalore' },
  { emoji: '☕', name: 'Beverages',  city: 'Bangalore' },
]

const POPULAR_CITIES = ['Bangalore', 'Mumbai', 'Delhi', 'Chennai', 'Hyderabad', 'Pune', 'Kolkata', 'Ahmedabad']

const OFFERS = [
  { code: 'WELCOME50', text: '₹50 OFF', sub: 'on your first order', color: '#3B82F6' },
  { code: 'DELULU20',  text: '20% OFF', sub: 'up to ₹100 on all orders', color: '#8B5CF6' },
  { code: 'FREEDEL',   text: 'FREE DELIVERY', sub: 'on orders above ₹299', color: '#059669' },
]

export default function Home() {
  const [city, setCity] = useState('')
  const navigate = useNavigate()

  const handleSearch = (e) => {
    e.preventDefault()
    const c = city.trim() || 'Bangalore'
    navigate(`/restaurants?city=${encodeURIComponent(c)}`)
  }

  return (
    <div className="home-page">

      {/* ════ HERO ════ */}
      <section className="hero">
        <div className="hero-bg-grid" />
        <div className="container">
          <div className="hero-content">
            <div className="hero-badge">🔥 Free delivery on first 3 orders</div>
            <h1 className="hero-h1">
              Hungry? <br />
              <span className="hero-highlight">Order in minutes.</span>
            </h1>
            <p className="hero-sub">
              Discover 1200+ restaurants · Real-time tracking · Always fresh
            </p>

            <form className="hero-search-form" onSubmit={handleSearch}>
              <div className="hss-wrap">
                <span className="hss-icon">📍</span>
                <input
                  className="hss-input"
                  placeholder="Enter your city (e.g. Bangalore)"
                  value={city}
                  onChange={e => setCity(e.target.value)}
                />
              </div>
              <button className="btn btn-primary btn-lg hss-btn" type="submit">
                Find Food
              </button>
            </form>

            <div className="hero-cities">
              <span className="hc-label">Try:</span>
              {POPULAR_CITIES.map(c => (
                <button key={c} className="hc-chip"
                  onClick={() => navigate(`/restaurants?city=${c}`)}>
                  {c}
                </button>
              ))}
            </div>

            <div className="hero-stats">
              {[
                { v: '1200+', l: 'Restaurants' },
                { v: '30min', l: 'Avg Delivery' },
                { v: '500K+', l: 'Happy Orders' },
                { v: '4.8★',  l: 'Avg Rating'  },
              ].map(s => (
                <div key={s.l} className="hs-item">
                  <strong>{s.v}</strong>
                  <span>{s.l}</span>
                </div>
              ))}
            </div>
          </div>

          {/* Hero visual */}
          <div className="hero-visual">
            <div className="hv-card hv-card-1">
              <span>🍔</span>
              <div>
                <div className="hvc-title">Burgers</div>
                <div className="hvc-sub">Ready in 25 min</div>
              </div>
            </div>
            <div className="hv-card hv-card-2">
              <span>🍕</span>
              <div>
                <div className="hvc-title">Pizza</div>
                <div className="hvc-sub">Free delivery</div>
              </div>
            </div>
            <div className="hv-card hv-card-3">
              <span>🍛</span>
              <div>
                <div className="hvc-title">Biryani</div>
                <div className="hvc-sub">₹50 off today</div>
              </div>
            </div>
            <div className="hv-emoji-ring">
              {['🍜','🌮','🍣','🧆','🥗','🍩'].map((e,i) => (
                <span key={i} className={`hve hve-${i}`}>{e}</span>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* ════ OFFERS STRIP ════ */}
      <section className="offers-strip">
        <div className="container offers-list">
          {OFFERS.map(o => (
            <div key={o.code} className="offer-card" style={{ '--oc': o.color }}>
              <div className="offer-badge">{o.text}</div>
              <div className="offer-sub">{o.sub}</div>
              <div className="offer-code">Use: <strong>{o.code}</strong></div>
            </div>
          ))}
        </div>
      </section>

      {/* ════ FOOD CATEGORIES ════ */}
      <section className="food-categories">
        <div className="container">
          <div className="section-header">
            <h2 className="section-title">What are you craving?</h2>
            <Link to="/restaurants?city=Bangalore" className="see-all">See all →</Link>
          </div>
          <div className="categories-grid">
            {FOOD_CATEGORIES.map(cat => (
              <button
                key={cat.name}
                className="cat-card"
                onClick={() => navigate(`/restaurants?city=${cat.city}&query=${cat.name}`)}
              >
                <div className="cat-emoji">{cat.emoji}</div>
                <div className="cat-name">{cat.name}</div>
              </button>
            ))}
          </div>
        </div>
      </section>

      {/* ════ QUICK BROWSE ════ */}
      <section className="quick-browse">
        <div className="container">
          <div className="section-header">
            <h2 className="section-title">Popular cities</h2>
          </div>
          <div className="city-cards">
            {[
              { name: 'Bangalore', emoji: '🏙️', count: '300+' },
              { name: 'Mumbai',    emoji: '🌊', count: '250+' },
              { name: 'Delhi',     emoji: '🕌', count: '280+' },
              { name: 'Chennai',   emoji: '🏛️', count: '180+' },
              { name: 'Hyderabad', emoji: '💎', count: '200+' },
              { name: 'Pune',      emoji: '🎓', count: '150+' },
            ].map(c => (
              <button key={c.name} className="city-card"
                onClick={() => navigate(`/restaurants?city=${c.name}`)}>
                <span className="city-card-emoji">{c.emoji}</span>
                <span className="city-card-name">{c.name}</span>
                <span className="city-card-count">{c.count} restaurants</span>
              </button>
            ))}
          </div>
        </div>
      </section>

      {/* ════ HOW IT WORKS ════ */}
      <section className="how-works">
        <div className="container">
          <h2 className="section-title" style={{textAlign:'center', marginBottom: 48}}>
            Order in 4 easy steps
          </h2>
          <div className="hw-steps">
            {[
              { n:'01', icon:'📍', t:'Set Location',  d:'Tell us your city to see nearby restaurants.' },
              { n:'02', icon:'🍽️', t:'Pick Your Food', d:'Browse menus, check ratings, add to cart.' },
              { n:'03', icon:'💳', t:'Pay Securely',   d:'UPI, Card, Wallet or Cash on Delivery.' },
              { n:'04', icon:'🛵', t:'Track Live',     d:'Watch your rider come to your door in real time.' },
            ].map((s, i) => (
              <div key={s.n} className="hw-step">
                <div className="hw-num">{s.n}</div>
                <div className="hw-icon">{s.icon}</div>
                <h3 className="hw-title">{s.t}</h3>
                <p className="hw-desc">{s.d}</p>
                {i < 3 && <div className="hw-arrow">→</div>}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* ════ CTA BANNER ════ */}
      <section className="cta-banner">
        <div className="container cta-inner">
          <div>
            <h2 className="cta-title">Are you a restaurant owner?</h2>
            <p className="cta-sub">Join 1200+ restaurants on Delulu Foods and grow your business.</p>
          </div>
          <Link to="/signup" className="btn btn-primary btn-lg">
            Register Your Restaurant →
          </Link>
        </div>
      </section>

    </div>
  )
}
