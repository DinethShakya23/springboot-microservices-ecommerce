import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import {
  ShoppingCart,
  Package,
  Users,
  TrendingUp,
  Clock,
  CheckCircle,
} from "lucide-react";
import { adminOrderApi } from "../../api";
import { formatPrice } from "../../components/Shared";
import toast from "react-hot-toast";

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadStats();
  }, []);

  const loadStats = async () => {
    try {
      const res = await adminOrderApi.getStatistics();
      setStats(res.data.data);
    } catch {
      toast.error("Failed to load statistics");
    } finally {
      setLoading(false);
    }
  };

  if (loading)
    return (
      <div className="spinner-wrap">
        <div className="spinner" />
      </div>
    );

  return (
    <div>
      <div className="page-header">
        <h1>Admin Dashboard</h1>
      </div>

      {stats ? (
        <>
          <div className="stat-grid">
            <div className="stat-card">
              <div
                className="stat-icon"
                style={{
                  background: "var(--primary-light)",
                  color: "var(--primary)",
                }}
              >
                <ShoppingCart size={24} />
              </div>
              <div className="stat-info">
                <span className="stat-label">Total Orders</span>
                <span className="stat-value">{stats.totalOrders ?? 0}</span>
              </div>
            </div>
            <div className="stat-card">
              <div
                className="stat-icon"
                style={{ background: "#fff3cd", color: "#856404" }}
              >
                <Clock size={24} />
              </div>
              <div className="stat-info">
                <span className="stat-label">Pending</span>
                <span className="stat-value">{stats.pendingOrders ?? 0}</span>
              </div>
            </div>
            <div className="stat-card">
              <div
                className="stat-icon"
                style={{ background: "#d4edda", color: "#155724" }}
              >
                <CheckCircle size={24} />
              </div>
              <div className="stat-info">
                <span className="stat-label">Completed</span>
                <span className="stat-value">{stats.completedOrders ?? 0}</span>
              </div>
            </div>
            <div className="stat-card">
              <div
                className="stat-icon"
                style={{ background: "#e8f5e9", color: "var(--primary)" }}
              >
                <TrendingUp size={24} />
              </div>
              <div className="stat-info">
                <span className="stat-label">Revenue</span>
                <span className="stat-value">
                  {formatPrice(stats.totalRevenue ?? 0)}
                </span>
              </div>
            </div>
          </div>

          {/* Status breakdown */}
          {stats.ordersByStatus && (
            <div className="card" style={{ marginTop: 24 }}>
              <div className="card-header">
                <h3>Orders by Status</h3>
              </div>
              <div className="card-body">
                <div className="table-container">
                  <table>
                    <thead>
                      <tr>
                        <th>Status</th>
                        <th style={{ textAlign: "right" }}>Count</th>
                      </tr>
                    </thead>
                    <tbody>
                      {Object.entries(stats.ordersByStatus).map(
                        ([status, count]) => (
                          <tr key={status}>
                            <td>
                              <span
                                className={`badge badge-${status.toLowerCase()}`}
                              >
                                {status}
                              </span>
                            </td>
                            <td style={{ textAlign: "right" }}>{count}</td>
                          </tr>
                        ),
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}
        </>
      ) : (
        <div className="alert alert-warning">
          Unable to load statistics. The statistics endpoint may not be
          available.
        </div>
      )}

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "repeat(auto-fit, minmax(200px, 1fr))",
          gap: 16,
          marginTop: 24,
        }}
      >
        <Link
          to="/admin/orders"
          className="card"
          style={{ textDecoration: "none" }}
        >
          <div
            className="card-body"
            style={{ display: "flex", alignItems: "center", gap: 12 }}
          >
            <Package size={24} color="var(--primary)" />
            <div>
              <strong>Manage Orders</strong>
              <p
                style={{ margin: 0, fontSize: 13, color: "var(--text-muted)" }}
              >
                View and update order statuses
              </p>
            </div>
          </div>
        </Link>
        <Link
          to="/admin/users"
          className="card"
          style={{ textDecoration: "none" }}
        >
          <div
            className="card-body"
            style={{ display: "flex", alignItems: "center", gap: 12 }}
          >
            <Users size={24} color="var(--primary)" />
            <div>
              <strong>Manage Users</strong>
              <p
                style={{ margin: 0, fontSize: 13, color: "var(--text-muted)" }}
              >
                Roles, activation and removal
              </p>
            </div>
          </div>
        </Link>
      </div>
    </div>
  );
}
