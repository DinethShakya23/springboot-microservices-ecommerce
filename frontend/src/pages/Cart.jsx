import { Link, useNavigate } from "react-router-dom";
import {
  Trash2,
  ShoppingBag,
  Minus,
  Plus,
  Package as PackageIcon,
  Clock,
} from "lucide-react";
import { useCart } from "../context/CartContext";
import { orderApi } from "../api";
import { formatPrice } from "../components/Shared";
import { useState } from "react";
import toast from "react-hot-toast";

export default function Cart() {
  const { cart, updateQuantity, removeItem, clearCart, fetchCart } = useCart();
  const [ordering, setOrdering] = useState(false);
  const [notes, setNotes] = useState("");
  const [pickupDuration, setPickupDuration] = useState("30");
  const navigate = useNavigate();

  const handleQuantityChange = async (productId, currentQty, delta) => {
    const newQty = currentQty + delta;
    if (newQty < 1) return;
    try {
      await updateQuantity(productId, newQty);
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to update");
    }
  };

  const handleRemove = async (productId, name) => {
    try {
      await removeItem(productId);
      toast.success(`${name} removed from cart`);
    } catch {
      toast.error("Failed to remove item");
    }
  };

  const handleCheckout = async () => {
    if (!pickupDuration) {
      toast.error("Please select a pickup time");
      return;
    }
    const durationMinutes = parseInt(pickupDuration);
    const pickupDate = new Date(Date.now() + durationMinutes * 60000);

    setOrdering(true);
    try {
      const payload = {
        ...(notes ? { notes } : {}),
        pickupTime: pickupDate.toISOString(),
      };
      const res = await orderApi.create(payload);
      toast.success("Order placed successfully!");
      await fetchCart();
      navigate(`/orders/${res.data.data.id}`);
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to place order");
    } finally {
      setOrdering(false);
    }
  };

  const items = cart?.items || [];

  if (items.length === 0) {
    return (
      <div className="empty-state">
        <ShoppingBag size={64} />
        <h3>Your cart is empty</h3>
        <p>Browse our products and add something you like!</p>
        <Link to="/products" className="btn btn-primary">
          Browse Products
        </Link>
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <h1>Shopping Cart</h1>
        <button
          className="btn btn-ghost btn-sm"
          onClick={() => {
            clearCart();
            toast.success("Cart cleared");
          }}
        >
          <Trash2 size={14} /> Clear Cart
        </button>
      </div>

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "1fr 360px",
          gap: 24,
          alignItems: "start",
        }}
      >
        {/* Cart items */}
        <div className="card">
          <div className="card-body">
            {items.map((item) => (
              <div key={item.productId} className="cart-item">
                <div className="cart-item-img">
                  {item.imageUrl ? (
                    <img
                      src={item.imageUrl}
                      alt={item.productName}
                      style={{
                        width: "100%",
                        height: "100%",
                        objectFit: "cover",
                        borderRadius: "var(--radius)",
                      }}
                    />
                  ) : (
                    <PackageIcon size={28} />
                  )}
                </div>
                <div className="cart-item-info">
                  <h4>{item.productName}</h4>
                  <span className="price">{formatPrice(item.price)} each</span>
                </div>
                <div className="cart-item-actions">
                  <div className="qty-control">
                    <button
                      onClick={() =>
                        handleQuantityChange(item.productId, item.quantity, -1)
                      }
                    >
                      <Minus size={14} />
                    </button>
                    <span>{item.quantity}</span>
                    <button
                      onClick={() =>
                        handleQuantityChange(item.productId, item.quantity, 1)
                      }
                    >
                      <Plus size={14} />
                    </button>
                  </div>
                  <button
                    className="btn btn-ghost btn-sm"
                    onClick={() =>
                      handleRemove(item.productId, item.productName)
                    }
                    title="Remove"
                  >
                    <Trash2 size={16} color="var(--danger)" />
                  </button>
                </div>
                <div className="cart-item-subtotal">
                  {formatPrice(item.price * item.quantity)}
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Order summary */}
        <div className="card" style={{ position: "sticky", top: 88 }}>
          <div className="card-header">
            <h3>Order Summary</h3>
          </div>
          <div className="card-body">
            <div className="summary-row">
              <span>Items ({cart?.itemCount || 0})</span>
              <span>{formatPrice(cart?.totalAmount)}</span>
            </div>
            <div className="summary-row total">
              <span>Total</span>
              <span>{formatPrice(cart?.totalAmount)}</span>
            </div>

            <div className="form-group" style={{ marginTop: 16 }}>
              <label className="form-label">Order Notes (optional)</label>
              <textarea
                className="form-input"
                rows={2}
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                placeholder="Any special instructions..."
                style={{ resize: "vertical" }}
              />
            </div>

            <div className="form-group" style={{ marginTop: 12 }}>
              <label className="form-label">
                <Clock
                  size={14}
                  style={{ marginRight: 4, verticalAlign: "middle" }}
                />
                Pickup Time <span style={{ color: "var(--danger)" }}>*</span>
              </label>
              <select
                className="form-input"
                value={pickupDuration}
                onChange={(e) => setPickupDuration(e.target.value)}
                required
              >
                <option value="15">15 minutes</option>
                <option value="30">30 minutes</option>
                <option value="45">45 minutes</option>
                <option value="60">1 hour</option>
                <option value="90">1.5 hours</option>
                <option value="120">2 hours</option>
              </select>
              <small style={{ color: "var(--text-muted)", fontSize: 12 }}>
                Select how long from now you'd like to pick up your order
              </small>
            </div>

            <button
              className="btn btn-primary btn-lg btn-block"
              onClick={handleCheckout}
              disabled={ordering}
            >
              {ordering ? "Placing Order..." : "Place Order"}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
