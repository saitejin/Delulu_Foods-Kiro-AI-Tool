import { Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import { CartProvider } from './context/CartContext'
import { ToastProvider } from './context/ToastContext'
import ProtectedRoute from './components/ProtectedRoute'
import Navbar from './components/Navbar'

// Pages
import Home               from './pages/Home'
import Login              from './pages/auth/Login'
import Signup             from './pages/auth/Signup'
import Restaurants        from './pages/Restaurants'
import RestaurantDetail   from './pages/RestaurantDetail'
import Cart               from './pages/Cart'
import Orders             from './pages/Orders'
import OrderDetail        from './pages/OrderDetail'
import Profile            from './pages/Profile'
import ChefDashboard      from './pages/chef/ChefDashboard'
import RegisterRestaurant from './pages/chef/RegisterRestaurant'

// Simple placeholder pages for Rider / Admin
const ComingSoon = ({ title }) => (
  <div className="container" style={{ paddingTop: 80 }}>
    <div className="empty-state">
      <div className="icon">🚧</div>
      <h3>{title}</h3>
      <p>This section is coming soon.</p>
    </div>
  </div>
)

export default function App() {
  return (
    <AuthProvider>
      <ToastProvider>
        <CartProvider>
          <Navbar />
          <Routes>
            {/* ── Public ── */}
            <Route path="/"  element={<Home />} />
            <Route path="/login"  element={<Login />} />
            <Route path="/signup" element={<Signup />} />
            <Route path="/restaurants"    element={<Restaurants />} />
            <Route path="/restaurants/:id" element={<RestaurantDetail />} />

            {/* ── Customer ── */}
            <Route path="/cart" element={
              <ProtectedRoute role="CUSTOMER"><Cart /></ProtectedRoute>
            }/>
            <Route path="/orders" element={
              <ProtectedRoute role="CUSTOMER"><Orders /></ProtectedRoute>
            }/>
            <Route path="/orders/:id" element={
              <ProtectedRoute role="CUSTOMER"><OrderDetail /></ProtectedRoute>
            }/>

            {/* ── Profile (all roles) ── */}
            <Route path="/profile"       element={<ProtectedRoute><Profile /></ProtectedRoute>}/>
            <Route path="/profile/setup" element={<ProtectedRoute><Profile /></ProtectedRoute>}/>

            {/* ── Chef ── */}
            <Route path="/chef/restaurants"      element={<ProtectedRoute role="CHEF"><ChefDashboard /></ProtectedRoute>}/>
            <Route path="/chef/restaurants/new"  element={<ProtectedRoute role="CHEF"><RegisterRestaurant /></ProtectedRoute>}/>
            <Route path="/chef/orders"           element={<ProtectedRoute role="CHEF"><ChefDashboard /></ProtectedRoute>}/>

            {/* ── Rider ── */}
            <Route path="/rider" element={
              <ProtectedRoute role="RIDER">
                <ComingSoon title="Rider Dashboard" />
              </ProtectedRoute>
            }/>

            {/* ── Admin ── */}
            <Route path="/admin" element={
              <ProtectedRoute role="ADMIN">
                <ComingSoon title="Admin Dashboard" />
              </ProtectedRoute>
            }/>

            {/* ── Fallback ── */}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </CartProvider>
      </ToastProvider>
    </AuthProvider>
  )
}
