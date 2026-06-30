import { createContext, useContext, useState, useEffect } from 'react'
import { cartAPI } from '../api/services'
import { useAuth } from './AuthContext'

const CartContext = createContext(null)

export function CartProvider({ children }) {
  const { user } = useAuth()
  const [cart, setCart] = useState(null)   // CartResponse from backend
  const [cartCount, setCartCount] = useState(0)

  // Fetch cart whenever user logs in
  useEffect(() => {
    if (user?.role === 'CUSTOMER') fetchCart()
    else { setCart(null); setCartCount(0) }
  }, [user])

  const fetchCart = async () => {
    try {
      const res = await cartAPI.getCart()
      const data = res.data.data
      setCart(data)
      setCartCount(data?.totalItemCount || 0)
    } catch { /* empty cart is fine */ }
  }

  const addToCart = async (restaurantId, menuItemId, quantity = 1) => {
    const res = await cartAPI.addItem({ restaurantId, menuItemId, quantity })
    const data = res.data.data
    setCart(data)
    setCartCount(data?.totalItemCount || 0)
    return data
  }

  const updateQty = async (menuItemId, qty) => {
    const res = await cartAPI.updateQty(menuItemId, qty)
    const data = res.data.data
    setCart(data)
    setCartCount(data?.totalItemCount || 0)
  }

  const removeItem = async (menuItemId) => {
    const res = await cartAPI.removeItem(menuItemId)
    const data = res.data.data
    setCart(data)
    setCartCount(data?.totalItemCount || 0)
  }

  const clearCart = async () => {
    await cartAPI.clearCart()
    setCart(null)
    setCartCount(0)
  }

  return (
    <CartContext.Provider value={{ cart, cartCount, fetchCart, addToCart, updateQty, removeItem, clearCart }}>
      {children}
    </CartContext.Provider>
  )
}

export const useCart = () => useContext(CartContext)
