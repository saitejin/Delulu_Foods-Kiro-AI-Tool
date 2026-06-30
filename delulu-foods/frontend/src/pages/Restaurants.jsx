import { useState, useEffect } from 'react'
import { useSearchParams } from 'react-router-dom'
import { restaurantAPI } from '../api/services'
import RestaurantCard from '../components/RestaurantCard'
import './Restaurants.css'

export default function Restaurants() {
  const [searchParams, setSearchParams] = useSearchParams()
  const cityParam = searchParams.get('city') || ''

  const [city, setCity] = useState(cityParam)
  const [query, setQuery] = useState('')
  const [restaurants, setRestaurants] = useState([])
  const [loading, setLoading] = useState(false)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [filter, setFilter] = useState('all')  // all | top-rated | veg

  useEffect(() => {
    if (cityParam) fetchRestaurants(cityParam, query, 0)
  }, [cityParam])

  const fetchRestaurants = async (c, q, p) => {
    if (!c) return
    setLoading(true)
    try {
      let res
      if (q) res = await restaurantAPI.search(c, q, p)
      else if (filter === 'top-rated') res = await restaurantAPI.topRated(c)
      else res = await restaurantAPI.browse(c, p)

      const data = res.data.data
      setRestaurants(data.content || data)
      setTotalPages(data.totalPages || 1)
      setPage(p)
    } catch { setRestaurants([]) }
    finally { setLoading(false) }
  }

  const handleSearch = (e) => {
    e.preventDefault()
    setSearchParams({ city })
    fetchRestaurants(city, query, 0)
  }

  const handleFilterChange = (f) => {
    setFilter(f)
    fetchRestaurants(city, query, 0)
  }

  return (
    <div className="restaurants-page">
      <div className="container">
        {/* Search bar */}
        <form className="restaurants-search" onSubmit={handleSearch}>
          <div className="rs-input-group">
            <input
              className="form-input"
              placeholder="City (e.g. Bangalore)"
              value={city}
              onChange={e => setCity(e.target.value)}
            />
            <input
              className="form-input"
              placeholder="Search restaurant or cuisine..."
              value={query}
              onChange={e => setQuery(e.target.value)}
            />
          </div>
          <button className="btn btn-primary" type="submit">Search</button>
        </form>

        {/* Filters */}
        {cityParam && (
          <div className="restaurant-filters">
            {[
              { key: 'all',       label: '🍽️ All' },
              { key: 'top-rated', label: '⭐ Top Rated' },
            ].map(f => (
              <button
                key={f.key}
                className={`filter-chip ${filter === f.key ? 'active' : ''}`}
                onClick={() => handleFilterChange(f.key)}
              >
                {f.label}
              </button>
            ))}
          </div>
        )}

        {/* Heading */}
        {cityParam && (
          <h2 className="page-title" style={{ marginBottom: 20 }}>
            Restaurants in {cityParam}
            {restaurants.length > 0 && <span className="count-badge">{restaurants.length}</span>}
          </h2>
        )}

        {/* Grid */}
        {loading ? (
          <div className="page-loader"><div className="spinner" /></div>
        ) : !cityParam ? (
          <div className="empty-state">
            <div className="icon">📍</div>
            <h3>Enter your city to find restaurants</h3>
            <p>Type your city above and hit Search</p>
          </div>
        ) : restaurants.length === 0 ? (
          <div className="empty-state">
            <div className="icon">🍽️</div>
            <h3>No restaurants found</h3>
            <p>Try a different city or search term</p>
          </div>
        ) : (
          <>
            <div className="grid-3">
              {restaurants.map(r => <RestaurantCard key={r.id} restaurant={r} />)}
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="pagination">
                <button
                  className="btn btn-ghost btn-sm"
                  disabled={page === 0}
                  onClick={() => fetchRestaurants(city, query, page - 1)}
                >← Prev</button>
                <span className="page-info">Page {page + 1} of {totalPages}</span>
                <button
                  className="btn btn-ghost btn-sm"
                  disabled={page >= totalPages - 1}
                  onClick={() => fetchRestaurants(city, query, page + 1)}
                >Next →</button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  )
}
