import {
  createContext,
  useContext,
  useState,
  useEffect,
  useCallback,
} from "react";
import { cartApi } from "../api";
import { useAuth } from "./AuthContext";

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { isAuthenticated } = useAuth();
  const [cart, setCart] = useState(null);
  const [cartCount, setCartCount] = useState(0);
  const [loading, setLoading] = useState(false);

  const fetchCart = useCallback(async () => {
    if (!isAuthenticated) {
      setCart(null);
      setCartCount(0);
      return;
    }
    try {
      setLoading(true);
      const res = await cartApi.getCart();
      setCart(res.data.data);
      setCartCount(res.data.data?.itemCount || 0);
    } catch {
      setCart(null);
      setCartCount(0);
    } finally {
      setLoading(false);
    }
  }, [isAuthenticated]);

  useEffect(() => {
    fetchCart();
  }, [fetchCart]);

  const addItem = async (productId, quantity = 1) => {
    const res = await cartApi.addItem(productId, quantity);
    setCart(res.data.data);
    setCartCount(res.data.data?.itemCount || 0);
    return res.data.data;
  };

  const updateQuantity = async (productId, quantity) => {
    const res = await cartApi.updateQuantity(productId, quantity);
    setCart(res.data.data);
    setCartCount(res.data.data?.itemCount || 0);
    return res.data.data;
  };

  const removeItem = async (productId) => {
    const res = await cartApi.removeItem(productId);
    setCart(res.data.data);
    setCartCount(res.data.data?.itemCount || 0);
    return res.data.data;
  };

  const clearCart = async () => {
    await cartApi.clearCart();
    setCart(null);
    setCartCount(0);
  };

  return (
    <CartContext.Provider
      value={{
        cart,
        cartCount,
        loading,
        fetchCart,
        addItem,
        updateQuantity,
        removeItem,
        clearCart,
      }}
    >
      {children}
    </CartContext.Provider>
  );
}

export const useCart = () => {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error("useCart must be used within CartProvider");
  return ctx;
};
