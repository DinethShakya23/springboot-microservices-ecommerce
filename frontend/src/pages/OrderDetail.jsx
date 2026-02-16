import { useState, useEffect, useCallback } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import {
  ArrowLeft,
  XCircle,
  Package,
  Clock,
  ChefHat,
  Truck,
  Timer,
} from "lucide-react";
import { orderApi } from "../api";
import { StatusBadge, formatPrice, formatDate } from "../components/Shared";
import toast from "react-hot-toast";

const STATUS_STEPS = [
  { key: "PENDING", label: "Pending", icon: Clock },
  { key: "PROCESSING", label: "Processing", icon: ChefHat },
  { key: "READY_TO_CLAIM", label: "Ready to Claim", icon: Package },
  { key: "COMPLETED", label: "Completed", icon: Truck },
];

export default function OrderDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadOrder = useCallback(async () => {
    setLoading(true);
    try {
      const res = await orderApi.getOrder(id);
      setOrder(res.data.data);
    } catch {
      toast.error("Failed to load order");
      navigate("/orders");
    } finally {
      setLoading(false);
    }
  }, [id, navigate]);

  useEffect(() => {
    loadOrder();
  }, [loadOrder]);

  const handleCancel = async () => {
    if (!window.confirm("Are you sure you want to cancel this order?")) return;
    try {
      await orderApi.cancel(id);
      toast.success("Order cancelled");
      loadOrder();
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to cancel");
    }
  };

  if (loading)
    return (
      <div className="spinner-wrap">
        <div className="spinner" />
      </div>
    );
  if (!order) return null;

  const isCancelled =
    order.status === "CANCELLED" || order.status === "REJECTED";
  const currentIdx = STATUS_STEPS.findIndex((s) => s.key === order.status);

  return (
    <div>
      <div className="page-header">
        <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
          <Link to="/orders" className="btn btn-ghost btn-sm">
            <ArrowLeft size={16} />
          </Link>
          <div>
            <h1 style={{ marginBottom: 4 }}>Order #{order.orderNumber}</h1>
            <span style={{ color: "var(--text-muted)", fontSize: 14 }}>
              Placed on {formatDate(order.createdAt)}
            </span>
          </div>
        </div>
        <div style={{ display: "flex", gap: 8, alignItems: "center" }}>
          <StatusBadge status={order.status} />
          {order.status === "PENDING" && (
            <button className="btn btn-danger btn-sm" onClick={handleCancel}>
              <XCircle size={14} /> Cancel
            </button>
          )}
        </div>
      </div>

      {/* Status timeline */}
      {!isCancelled && (
        <div className="card" style={{ marginBottom: 24 }}>
          <div className="card-body">
            <div className="order-timeline">
              {STATUS_STEPS.map((step, i) => {
                const Icon = step.icon;
                const done = i <= currentIdx;
                return (
                  <div
                    key={step.key}
                    className={`timeline-step ${done ? "active" : ""} ${i === currentIdx ? "current" : ""}`}
                  >
                    <div className="timeline-icon">
                      <Icon size={18} />
                    </div>
                    <span className="timeline-label">{step.label}</span>
                    {i < STATUS_STEPS.length - 1 && (
                      <div
                        className={`timeline-connector ${i < currentIdx ? "active" : ""}`}
                      />
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {isCancelled && (
        <div className="alert alert-danger" style={{ marginBottom: 24 }}>
          This order has been <strong>{order.status.toLowerCase()}</strong>.
          {order.rejectionNotes && <> Reason: {order.rejectionNotes}</>}
        </div>
      )}

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "1fr 340px",
          gap: 24,
          alignItems: "start",
        }}
      >
        {/* Items */}
        <div className="card">
          <div className="card-header">
            <h3>Items</h3>
          </div>
          <div className="card-body" style={{ padding: 0 }}>
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>Product</th>
                    <th style={{ textAlign: "center" }}>Qty</th>
                    <th style={{ textAlign: "right" }}>Price</th>
                    <th style={{ textAlign: "right" }}>Subtotal</th>
                  </tr>
                </thead>
                <tbody>
                  {(order.items || []).map((item, i) => (
                    <tr key={i}>
                      <td>
                        {item.productName || `Product #${item.productId}`}
                      </td>
                      <td style={{ textAlign: "center" }}>{item.quantity}</td>
                      <td style={{ textAlign: "right" }}>
                        {formatPrice(item.price)}
                      </td>
                      <td style={{ textAlign: "right" }}>
                        {formatPrice(item.price * item.quantity)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>

        {/* Summary */}
        <div className="card" style={{ position: "sticky", top: 88 }}>
          <div className="card-header">
            <h3>Summary</h3>
          </div>
          <div className="card-body">
            <div className="summary-row">
              <span>Subtotal</span>
              <span>{formatPrice(order.totalAmount)}</span>
            </div>
            <div className="summary-row">
              <span>Items</span>
              <span>{order.totalItems}</span>
            </div>
            <div className="summary-row total">
              <span>Total</span>
              <span>{formatPrice(order.totalAmount)}</span>
            </div>
            {order.pickupTime && (
              <div
                style={{
                  marginTop: 16,
                  padding: 12,
                  background: "var(--info-bg, #eff6ff)",
                  borderRadius: "var(--radius)",
                  fontSize: 14,
                  display: "flex",
                  alignItems: "center",
                  gap: 8,
                }}
              >
                <Timer size={16} color="var(--info)" />
                <div>
                  <strong>Pickup Time</strong>
                  <div style={{ color: "var(--text-secondary)" }}>
                    {new Date(order.pickupTime).toLocaleString()}
                  </div>
                </div>
              </div>
            )}
            {order.notes && (
              <div
                style={{
                  marginTop: 16,
                  padding: 12,
                  background: "var(--bg)",
                  borderRadius: "var(--radius)",
                  fontSize: 14,
                }}
              >
                <strong>Notes:</strong> {order.notes}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
