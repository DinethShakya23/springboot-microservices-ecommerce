import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import {
  ShoppingCart,
  Package,
  Users,
  TrendingUp,
  Clock,
  CheckCircle,
  ArrowRight,
  AlertCircle,
  RefreshCw,
  Timer,
  ChefHat,
  Truck,
} from "lucide-react";
import { adminOrderApi } from "../../api";
import { StatusBadge, formatPrice } from "../../components/Shared";
import { useActivityLog } from "../../context/useActivityLog";
import toast from "react-hot-toast";

const STATUS_FLOW = {
  PENDING: {
    next: "PROCESSING",
    label: "Accept",
    icon: ChefHat,
    color: "#3b82f6",
  },
  PROCESSING: {
    next: "READY_TO_CLAIM",
    label: "Ready",
    icon: Package,
    color: "#16a34a",
  },
  READY_TO_CLAIM: {
    next: "COMPLETED",
    label: "Complete",
    icon: Truck,
    color: "#7c3aed",
  },
};

/* Priority scoring: lower = higher priority */
function getOrderPriority(order) {
  const statusWeight =
    order.status === "PENDING" ? 0 : order.status === "PROCESSING" ? 1 : 2;
  let timeScore = 999999;
  if (order.pickupTime) {
    const remaining = (new Date(order.pickupTime) - new Date()) / 60000;
    timeScore = Math.max(remaining, -9999);
  }
  const itemScore = -(order.totalItems || 0);
  return statusWeight * 1000000 + timeScore * 10 + itemScore;
}

function getRemainingTime(pickupTime) {
  if (!pickupTime) return null;
  const now = new Date();
  // Backend sends LocalDateTime without timezone — parse as UTC
  let pickup;
  if (Array.isArray(pickupTime)) {
    // Jackson array format: [year, month, day, hour, min, sec, nano]
    const [y, mo, d, h = 0, m = 0, s = 0] = pickupTime;
    pickup = new Date(Date.UTC(y, mo - 1, d, h, m, s));
  } else if (typeof pickupTime === "string") {
    // Ensure UTC interpretation by appending Z if missing
    pickup = new Date(pickupTime.endsWith("Z") ? pickupTime : pickupTime + "Z");
  } else {
    pickup = new Date(pickupTime);
  }
  if (isNaN(pickup.getTime())) return null;
  const diff = pickup - now;

  if (diff <= 0) {
    const overdue = Math.abs(diff);
    const mins = Math.floor(overdue / 60000);
    if (mins < 60) return { text: `${mins}m overdue`, overdue: true };
    const hrs = Math.floor(mins / 60);
    return { text: `${hrs}h ${mins % 60}m overdue`, overdue: true };
  }

  const mins = Math.floor(diff / 60000);
  if (mins < 60)
    return { text: `${mins}m left`, overdue: false, urgent: mins < 15 };
  const hrs = Math.floor(mins / 60);
  if (hrs < 24)
    return {
      text: `${hrs}h ${mins % 60}m left`,
      overdue: false,
      urgent: hrs < 1,
    };
  const days = Math.floor(hrs / 24);
  return { text: `${days}d ${hrs % 24}h left`, overdue: false, urgent: false };
}

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [recentOrders, setRecentOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [updatingOrder, setUpdatingOrder] = useState(null);
  const { liveOrders, liveStats, sseConnected } = useActivityLog();

  // Sync live data from SSE context
  useEffect(() => {
    if (liveOrders) {
      const sorted = [...liveOrders];
      sorted.sort((a, b) => getOrderPriority(a) - getOrderPriority(b));
      setRecentOrders(sorted);
    }
  }, [liveOrders]);

  useEffect(() => {
    if (liveStats) setStats(liveStats);
  }, [liveStats]);

  // Initial data load
  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [statsRes, ordersRes] = await Promise.all([
        adminOrderApi.getStatistics(),
        adminOrderApi.getDashboardOrders(),
      ]);
      setStats(statsRes.data.data);
      const activeOrders = ordersRes.data.data || [];
      activeOrders.sort((a, b) => getOrderPriority(a) - getOrderPriority(b));
      setRecentOrders(activeOrders);
    } catch {
      toast.error("Failed to load dashboard data");
    } finally {
      setLoading(false);
    }
  };

  const handleStatusChange = async (e, orderId, nextStatus) => {
    e.preventDefault();
    e.stopPropagation();
    setUpdatingOrder(orderId);
    try {
      await adminOrderApi.updateStatus(orderId, nextStatus);
      toast.success(
        `Order updated to ${nextStatus.toLowerCase().replace("_", " ")}`,
      );
    } catch (err) {
      toast.error(err.response?.data?.message || "Update failed");
    } finally {
      setUpdatingOrder(null);
    }
  };

  if (loading)
    return (
      <div className="spinner-wrap">
        <div className="spinner" />
      </div>
    );

  const statCards = [
    {
      label: "Total Orders",
      value: stats?.totalCount ?? 0,
      icon: ShoppingCart,
      color: "#3b82f6",
      bg: "#eff6ff",
    },
    {
      label: "Pending",
      value: stats?.pendingCount ?? 0,
      icon: Clock,
      color: "#d97706",
      bg: "#fffbeb",
      link: "/admin/orders?status=PENDING",
    },
    {
      label: "Completed",
      value: stats?.completedCount ?? 0,
      icon: CheckCircle,
      color: "#16a34a",
      bg: "#f0fdf4",
    },
    {
      label: "Revenue",
      value: formatPrice(stats?.totalRevenue ?? 0),
      icon: TrendingUp,
      color: "#7c3aed",
      bg: "#f5f3ff",
    },
  ];

  return (
    <div className="admin-page">
      <div className="admin-page-header">
        <div>
          <h1>Dashboard</h1>
          <p className="admin-page-subtitle">
            Overview of your store
            {sseConnected && (
              <span
                style={{
                  marginLeft: 8,
                  color: "#16a34a",
                  fontSize: 13,
                  fontWeight: 500,
                }}
              >
                • Live
              </span>
            )}
          </p>
        </div>
        <button className="btn btn-outline btn-sm" onClick={loadData}>
          <RefreshCw size={14} /> Refresh
        </button>
      </div>

      {/* Stat Cards - compact */}
      <div className="admin-stats-grid admin-stats-compact">
        {statCards.map((s) => {
          const Icon = s.icon;
          return (
            <div className="admin-stat-card" key={s.label}>
              <div className="admin-stat-card-inner">
                <div>
                  <p className="admin-stat-label">{s.label}</p>
                  <h2 className="admin-stat-value">{s.value}</h2>
                </div>
                <div
                  className="admin-stat-icon"
                  style={{ background: s.bg, color: s.color }}
                >
                  <Icon size={20} />
                </div>
              </div>
              {s.link && (
                <Link to={s.link} className="admin-stat-link">
                  View all <ArrowRight size={14} />
                </Link>
              )}
            </div>
          );
        })}
      </div>

      {/* Content Grid - wider orders, narrower status */}
      <div className="admin-content-grid admin-content-grid-wide">
        {/* Active Orders (priority sorted) */}
        <div className="admin-card">
          <div className="admin-card-header">
            <h3>
              <Package size={18} /> Active Orders
            </h3>
            <Link to="/admin/orders" className="btn btn-ghost btn-sm">
              View all <ArrowRight size={14} />
            </Link>
          </div>
          <div
            className="admin-card-body"
            style={{
              padding: 0,
              maxHeight: "calc(100vh - 300px)",
              overflowY: "auto",
            }}
          >
            {recentOrders.length === 0 ? (
              <div className="empty-state" style={{ padding: 32 }}>
                <AlertCircle size={32} />
                <p>No active orders</p>
              </div>
            ) : (
              <div className="admin-order-list">
                {recentOrders.map((order) => {
                  const remaining = getRemainingTime(order.pickupTime);
                  const flow = STATUS_FLOW[order.status];
                  const isUpdating = updatingOrder === order.id;
                  return (
                    <Link
                      key={order.id}
                      to={`/admin/orders/${order.id}`}
                      className="admin-order-row"
                    >
                      <div className="admin-order-info">
                        <span className="admin-order-number">
                          #{order.orderNumber}
                        </span>
                        <span className="admin-order-customer">
                          {order.customerName || "Guest"}
                        </span>
                      </div>
                      <div className="admin-order-meta">
                        <StatusBadge status={order.status} />
                        {remaining && (
                          <span
                            style={{
                              display: "inline-flex",
                              alignItems: "center",
                              gap: 4,
                              fontSize: 12,
                              fontWeight: 600,
                              padding: "2px 8px",
                              borderRadius: 12,
                              background: remaining.overdue
                                ? "var(--danger-bg, #fef2f2)"
                                : remaining.urgent
                                  ? "var(--warning-bg, #fffbeb)"
                                  : "var(--info-bg, #eff6ff)",
                              color: remaining.overdue
                                ? "var(--danger)"
                                : remaining.urgent
                                  ? "var(--warning)"
                                  : "var(--info)",
                            }}
                          >
                            <Timer size={12} />
                            {remaining.text}
                          </span>
                        )}
                        <span className="admin-order-amount">
                          {formatPrice(order.totalAmount)}
                        </span>
                        {/* Inline status actions */}
                        <div
                          className="admin-order-actions"
                          onClick={(e) => e.preventDefault()}
                        >
                          {flow && (
                            <button
                              className="btn-status-action"
                              style={{ background: flow.color, color: "#fff" }}
                              disabled={isUpdating}
                              onClick={(e) =>
                                handleStatusChange(e, order.id, flow.next)
                              }
                              title={flow.label}
                            >
                              {isUpdating ? (
                                <RefreshCw size={12} className="spin" />
                              ) : (
                                <flow.icon size={12} />
                              )}
                              {flow.label}
                            </button>
                          )}
                        </div>
                      </div>
                    </Link>
                  );
                })}
              </div>
            )}
          </div>
        </div>

        {/* Right column: Status Breakdown + Quick Actions */}
        <div style={{ display: "flex", flexDirection: "column", gap: 20 }}>
          {/* Orders by Status */}
          <div className="admin-card">
            <div className="admin-card-header">
              <h3>
                <TrendingUp size={18} /> Status Breakdown
              </h3>
            </div>
            <div className="admin-card-body">
              {stats ? (
                <div className="admin-status-list">
                  {[
                    { status: "PENDING", count: stats.pendingCount ?? 0 },
                    { status: "PROCESSING", count: stats.processingCount ?? 0 },
                    {
                      status: "READY_TO_CLAIM",
                      count: stats.readyToClaimCount ?? 0,
                    },
                    { status: "COMPLETED", count: stats.completedCount ?? 0 },
                    { status: "REJECTED", count: stats.rejectedCount ?? 0 },
                  ]
                    .filter((s) => s.count > 0)
                    .map(({ status, count }) => {
                      const total = stats.totalCount || 1;
                      const pct = Math.round((count / total) * 100);
                      return (
                        <div className="admin-status-row" key={status}>
                          <div className="admin-status-info">
                            <StatusBadge status={status} />
                            <span className="admin-status-count">{count}</span>
                          </div>
                          <div className="admin-progress-bar">
                            <div
                              className="admin-progress-fill"
                              style={{
                                width: `${pct}%`,
                                background:
                                  status === "COMPLETED"
                                    ? "var(--primary)"
                                    : status === "PENDING"
                                      ? "var(--warning)"
                                      : status === "REJECTED"
                                        ? "var(--danger)"
                                        : "var(--info)",
                              }}
                            />
                          </div>
                          <span className="admin-status-pct">{pct}%</span>
                        </div>
                      );
                    })}
                </div>
              ) : (
                <div className="empty-state" style={{ padding: 32 }}>
                  <AlertCircle size={32} />
                  <p>No data available</p>
                </div>
              )}
            </div>
          </div>

          {/* Quick Actions */}
          <div className="admin-card">
            <div className="admin-card-header">
              <h3>
                <ArrowRight size={18} /> Quick Actions
              </h3>
            </div>
            <div className="admin-card-body" style={{ padding: 12 }}>
              <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>
                <Link
                  to="/admin/orders?status=PENDING"
                  className="admin-action-card"
                >
                  <Clock size={20} />
                  <span>Pending Orders</span>
                  {(stats?.pendingCount ?? 0) > 0 && (
                    <span className="admin-action-badge">
                      {stats.pendingCount}
                    </span>
                  )}
                </Link>
                <Link to="/admin/orders" className="admin-action-card">
                  <Package size={20} />
                  <span>All Orders</span>
                </Link>
                <Link to="/admin/users" className="admin-action-card">
                  <Users size={20} />
                  <span>Manage Users</span>
                </Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
