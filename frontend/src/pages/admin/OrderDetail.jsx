import { useState, useEffect, useCallback } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import {
  ArrowLeft,
  XCircle,
  Clock,
  ChefHat,
  Package,
  Truck,
  CheckCircle,
  AlertTriangle,
  Timer,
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
      toast.success(`Order ${flow.next.toLowerCase().replace("_", " ")}`);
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
    <div className="admin-page">
      {/* Header */}
      <div className="admin-page-header">
        <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
          <Link to="/admin/orders" className="btn btn-outline btn-sm">
            <ArrowLeft size={16} />
          </Link>
          <div>
            <h1>Order #{order.orderNumber}</h1>
            <p className="admin-page-subtitle">
              {order.customerName && <>{order.customerName} &middot; </>}
              {formatDate(order.createdAt)}
            </p>
          </div>
        </div>
        <StatusBadge status={order.status} />
      </div>

      {/* Status alerts */}
      {order.status === "REJECTED" && (
        <div className="admin-alert admin-alert-danger">
          <AlertTriangle size={18} />
          <div>
            <strong>Order Rejected</strong>
            {order.rejectionNotes && <p>{order.rejectionNotes}</p>}
          </div>
        </div>
      )}
      {order.status === "CANCELLED" && (
        <div className="admin-alert admin-alert-warning">
          <AlertTriangle size={18} />
          <span>This order was cancelled by the customer.</span>
        </div>
      )}
      {order.status === "COMPLETED" && (
        <div className="admin-alert admin-alert-success">
          <CheckCircle size={18} />
          <span>This order has been completed successfully.</span>
        </div>
      )}

      {/* Timeline */}
      {!isFinal && (
        <div className="admin-card" style={{ marginBottom: 20 }}>
          <div className="admin-timeline">
            {STATUS_STEPS.map((step, i) => {
              const Icon = step.icon;
              const done = i <= currentIdx;
              return (
                <div
                  key={step.key}
                  className={`admin-timeline-step ${done ? "done" : ""} ${i === currentIdx ? "current" : ""}`}
                >
                  <div className="admin-timeline-icon">
                    <Icon size={18} />
                  </div>
                  <span className="admin-timeline-label">{step.label}</span>
                  {i < STATUS_STEPS.length - 1 && (
                    <div
                      className={`admin-timeline-line ${i < currentIdx ? "done" : ""}`}
                    />
                  )}
                </div>
              );
            })}
          </div>
        </div>
      )}

      {/* Actions */}
      {!isFinal && (
        <div className="admin-card" style={{ marginBottom: 20 }}>
          <div className="admin-card-header">
            <h3>Actions</h3>
          </div>
          <div
            className="admin-card-body"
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
            {order.status !== "COMPLETED" && (
              <>
                {!showReject ? (
                  <button
                    className="btn btn-danger"
                    onClick={() => setShowReject(true)}
                  >
                    <XCircle size={14} /> Reject Order
                  </button>
                ) : (
                  <div className="admin-reject-form">
                    <div className="form-group" style={{ flex: 1, margin: 0 }}>
                      <label className="form-label">Rejection Reason</label>
                      <input
                        className="form-input"
                        value={rejectReason}
                        onChange={(e) => setRejectReason(e.target.value)}
                        placeholder="Enter reason for rejection..."
                      />
                    </div>
                    <button
                      className="btn btn-danger"
                      onClick={handleReject}
                      disabled={updating}
                    >
                      {updating ? "Rejecting..." : "Confirm"}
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

      {/* Items + Summary grid */}
      <div className="admin-detail-grid">
        <div className="admin-card">
          <div className="admin-card-header">
            <h3>Order Items</h3>
          </div>
          <div className="admin-table-wrap">
            <table className="admin-table">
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
                      <strong>
                        {item.productName || `Product #${item.productId}`}
                      </strong>
                    </td>
                    <td style={{ textAlign: "center" }}>{item.quantity}</td>
                    <td style={{ textAlign: "right" }}>
                      {formatPrice(item.price)}
                    </td>
                    <td style={{ textAlign: "right" }}>
                      <strong>{formatPrice(item.price * item.quantity)}</strong>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className="admin-card admin-summary-card">
          <div className="admin-card-header">
            <h3>Summary</h3>
          </div>
          <div className="admin-card-body">
            <div className="admin-summary-row">
              <span>Items</span>
              <span>{order.totalItems}</span>
            </div>
            <div className="admin-summary-row admin-summary-total">
              <span>Total</span>
              <span>{formatPrice(order.totalAmount)}</span>
            </div>
            {order.pickupTime && (
              <div
                style={{
                  marginTop: 12,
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
              <div className="admin-customer-notes">
                <strong>Customer Notes</strong>
                <p>{order.notes}</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
