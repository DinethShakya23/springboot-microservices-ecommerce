import { useState, useEffect, useCallback } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import {
  ArrowLeft,
  XCircle,
  Clock,
  ChefHat,
  Package,
  Truck,
} from "lucide-react";
import { adminOrderApi } from "../../api";
import { StatusBadge, formatPrice, formatDate } from "../../components/Shared";
import toast from "react-hot-toast";

const STATUS_FLOW = {
  PENDING: { next: "PROCESSING", label: "Accept & Process", icon: ChefHat },
  PROCESSING: { next: "READY_TO_CLAIM", label: "Mark Ready", icon: Package },
  READY_TO_CLAIM: { next: "COMPLETED", label: "Complete Order", icon: Truck },
};

const STATUS_STEPS = [
  { key: "PENDING", label: "Pending", icon: Clock },
  { key: "PROCESSING", label: "Processing", icon: ChefHat },
  { key: "READY_TO_CLAIM", label: "Ready to Claim", icon: Package },
  { key: "COMPLETED", label: "Completed", icon: Truck },
];

export default function AdminOrderDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [updating, setUpdating] = useState(false);
  const [rejectReason, setRejectReason] = useState("");
  const [showReject, setShowReject] = useState(false);

  const loadOrder = useCallback(async () => {
    setLoading(true);
    try {
      const res = await adminOrderApi.getOrder(id);
      setOrder(res.data.data);
    } catch {
      toast.error("Failed to load order");
      navigate("/admin/orders");
    } finally {
      setLoading(false);
    }
  }, [id, navigate]);

  useEffect(() => {
    loadOrder();
  }, [loadOrder]);

  const handleAdvance = async () => {
    const flow = STATUS_FLOW[order.status];
    if (!flow) return;
    setUpdating(true);
    try {
      await adminOrderApi.updateStatus(id, flow.next);
      toast.success(`Order ${flow.next.toLowerCase()}`);
      loadOrder();
    } catch (err) {
      toast.error(err.response?.data?.message || "Update failed");
    } finally {
      setUpdating(false);
    }
  };

  const handleReject = async () => {
    if (!rejectReason.trim()) return toast.error("Please enter a reason");
    setUpdating(true);
    try {
      await adminOrderApi.reject(id, rejectReason);
      toast.success("Order rejected");
      setShowReject(false);
      loadOrder();
    } catch (err) {
      toast.error(err.response?.data?.message || "Rejection failed");
    } finally {
      setUpdating(false);
    }
  };

  if (loading)
    return (
      <div className="spinner-wrap">
        <div className="spinner" />
      </div>
    );
  if (!order) return null;

  const flow = STATUS_FLOW[order.status];
  const isFinal = ["COMPLETED", "CANCELLED", "REJECTED"].includes(order.status);
  const currentIdx = STATUS_STEPS.findIndex((s) => s.key === order.status);

  return (
    <div>
      <div className="page-header">
        <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
          <Link to="/admin/orders" className="btn btn-ghost btn-sm">
            <ArrowLeft size={16} />
          </Link>
          <div>
            <h1 style={{ marginBottom: 4 }}>Order #{order.orderNumber}</h1>
            <span style={{ color: "var(--text-muted)", fontSize: 14 }}>
              {order.customerName && <>{order.customerName} &middot; </>}
              {formatDate(order.createdAt)}
            </span>
          </div>
        </div>
        <StatusBadge status={order.status} />
      </div>

      {/* Timeline */}
      {!isFinal && (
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

      {order.status === "REJECTED" && (
        <div className="alert alert-danger" style={{ marginBottom: 24 }}>
          <strong>Rejected</strong>
          {order.rejectionNotes && <> — {order.rejectionNotes}</>}
        </div>
      )}
      {order.status === "CANCELLED" && (
        <div className="alert alert-warning" style={{ marginBottom: 24 }}>
          This order was cancelled by the customer.
        </div>
      )}

      {/* Actions */}
      {!isFinal && (
        <div className="card" style={{ marginBottom: 24 }}>
          <div className="card-header">
            <h3>Actions</h3>
          </div>
          <div
            className="card-body"
            style={{
              display: "flex",
              gap: 12,
              flexWrap: "wrap",
              alignItems: "flex-start",
            }}
          >
            {flow && (
              <button
                className="btn btn-primary"
                onClick={handleAdvance}
                disabled={updating}
              >
                {flow.icon && <flow.icon size={14} />}{" "}
                {updating ? "Updating..." : flow.label}
              </button>
            )}
            {!isFinal && order.status !== "COMPLETED" && (
              <>
                {!showReject ? (
                  <button
                    className="btn btn-danger"
                    onClick={() => setShowReject(true)}
                  >
                    <XCircle size={14} /> Reject
                  </button>
                ) : (
                  <div
                    style={{
                      display: "flex",
                      gap: 8,
                      alignItems: "flex-end",
                      flex: 1,
                    }}
                  >
                    <div className="form-group" style={{ flex: 1, margin: 0 }}>
                      <label className="form-label">Rejection Reason</label>
                      <input
                        className="form-input"
                        value={rejectReason}
                        onChange={(e) => setRejectReason(e.target.value)}
                        placeholder="Reason for rejection"
                      />
                    </div>
                    <button
                      className="btn btn-danger"
                      onClick={handleReject}
                      disabled={updating}
                    >
                      {updating ? "Rejecting..." : "Confirm Reject"}
                    </button>
                    <button
                      className="btn btn-ghost"
                      onClick={() => {
                        setShowReject(false);
                        setRejectReason("");
                      }}
                    >
                      Cancel
                    </button>
                  </div>
                )}
              </>
            )}
          </div>
        </div>
      )}

      {/* Items + Summary */}
      <div
        style={{
          display: "grid",
          gridTemplateColumns: "1fr 340px",
          gap: 24,
          alignItems: "start",
        }}
      >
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

        <div className="card" style={{ position: "sticky", top: 88 }}>
          <div className="card-header">
            <h3>Summary</h3>
          </div>
          <div className="card-body">
            <div className="summary-row">
              <span>Items</span>
              <span>{order.totalItems}</span>
            </div>
            <div className="summary-row total">
              <span>Total</span>
              <span>{formatPrice(order.totalAmount)}</span>
            </div>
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
                <strong>Customer Notes:</strong> {order.notes}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
