import { useState, useEffect } from "react";
import { Trash2, UserCheck, UserX, Users, RefreshCw } from "lucide-react";
import { adminUserApi } from "../../api";
import { formatDate } from "../../components/Shared";
import toast from "react-hot-toast";

export default function AdminUsers() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState("ALL");

  useEffect(() => {
    loadUsers();
  }, []);

  const loadUsers = async () => {
    setLoading(true);
    try {
      const res = await adminUserApi.getUsers();
      setUsers(res.data.data || []);
    } catch {
      toast.error("Failed to load users");
    } finally {
      setLoading(false);
    }
  };

  const toggleStatus = async (user) => {
    const newEnabled = !user.enabled;
    try {
      await adminUserApi.updateStatus(user.id, newEnabled);
      toast.success(`User ${newEnabled ? "enabled" : "disabled"}`);
      loadUsers();
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to update status");
    }
  };

  const deleteUser = async (user) => {
    if (
      !window.confirm(`Delete user "${user.username}"? This cannot be undone.`)
    )
      return;
    try {
      await adminUserApi.deleteUser(user.id);
      toast.success("User deleted");
      loadUsers();
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to delete");
    }
  };

  const filtered = users.filter((u) => {
    if (filter === "ADMIN") return u.role === "ADMIN";
    if (filter === "CUSTOMER") return u.role === "CUSTOMER";
    if (filter === "DISABLED") return !u.enabled;
    return true;
  });

  const adminCount = users.filter((u) => u.role === "ADMIN").length;
  const customerCount = users.filter((u) => u.role === "CUSTOMER").length;
  const disabledCount = users.filter((u) => !u.enabled).length;

  return (
    <div className="admin-page">
      <div className="admin-page-header">
        <div>
          <h1>Users</h1>
          <p className="admin-page-subtitle">
            {users.length} total user{users.length !== 1 ? "s" : ""}
          </p>
        </div>
        <button className="btn btn-outline btn-sm" onClick={loadUsers}>
          <RefreshCw size={14} /> Refresh
        </button>
      </div>

      {/* Summary cards */}
      <div className="admin-stats-grid" style={{ marginBottom: 20 }}>
        <div
          className="admin-stat-card"
          style={{ borderLeftColor: "var(--primary)" }}
        >
          <div className="admin-stat-card-inner">
            <div>
              <div className="admin-stat-label">Total Users</div>
              <div className="admin-stat-value">{users.length}</div>
            </div>
            <div
              className="admin-stat-icon"
              style={{ background: "var(--primary-light, #e8f0fe)" }}
            >
              <Users size={20} color="var(--primary)" />
            </div>
          </div>
        </div>
        <div
          className="admin-stat-card"
          style={{ borderLeftColor: "var(--warning)" }}
        >
          <div className="admin-stat-card-inner">
            <div>
              <div className="admin-stat-label">Admins</div>
              <div className="admin-stat-value">{adminCount}</div>
            </div>
            <div className="admin-stat-icon" style={{ background: "#fef3cd" }}>
              <Shield size={20} color="var(--warning)" />
            </div>
          </div>
        </div>
        <div
          className="admin-stat-card"
          style={{ borderLeftColor: "var(--info, #17a2b8)" }}
        >
          <div className="admin-stat-card-inner">
            <div>
              <div className="admin-stat-label">Customers</div>
              <div className="admin-stat-value">{customerCount}</div>
            </div>
            <div className="admin-stat-icon" style={{ background: "#d1ecf1" }}>
              <UserCheck size={20} color="var(--info, #17a2b8)" />
            </div>
          </div>
        </div>
        <div
          className="admin-stat-card"
          style={{ borderLeftColor: "var(--danger)" }}
        >
          <div className="admin-stat-card-inner">
            <div>
              <div className="admin-stat-label">Disabled</div>
              <div className="admin-stat-value">{disabledCount}</div>
            </div>
            <div className="admin-stat-icon" style={{ background: "#f8d7da" }}>
              <UserX size={20} color="var(--danger)" />
            </div>
          </div>
        </div>
      </div>

      {/* Filter tabs */}
      <div className="admin-filter-bar">
        {[
          { key: "ALL", label: "All Users" },
          { key: "ADMIN", label: "Admins" },
          { key: "CUSTOMER", label: "Customers" },
          { key: "DISABLED", label: "Disabled" },
        ].map((f) => (
          <button
            key={f.key}
            className={`admin-filter-tab ${filter === f.key ? "active" : ""}`}
            onClick={() => setFilter(f.key)}
          >
            {f.label}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="spinner-wrap">
          <div className="spinner" />
        </div>
      ) : filtered.length === 0 ? (
        <div className="admin-card">
          <div className="empty-state" style={{ padding: 48 }}>
            <Users size={40} />
            <h3>No users found</h3>
          </div>
        </div>
      ) : (
        <div className="admin-card">
          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>User</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Status</th>
                  <th>Joined</th>
                  <th style={{ width: 120 }}>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((user) => (
                  <tr key={user.id}>
                    <td>
                      <div className="admin-user-cell">
                        <div className="admin-user-avatar-sm">
                          {(
                            user.firstName?.[0] || user.username[0]
                          ).toUpperCase()}
                        </div>
                        <div>
                          <strong>{user.username}</strong>
                          <div className="admin-cell-muted">
                            {user.firstName} {user.lastName}
                          </div>
                        </div>
                      </div>
                    </td>
                    <td>
                      <span className="admin-cell-muted">{user.email}</span>
                    </td>
                    <td>
                      <span
                        className={`badge ${user.role === "ADMIN" ? "badge-warning" : "badge-info"}`}
                      >
                        {user.role}
                      </span>
                    </td>
                    <td>
                      <span
                        className={`badge ${user.enabled ? "badge-completed" : "badge-rejected"}`}
                      >
                        {user.enabled ? "Active" : "Disabled"}
                      </span>
                    </td>
                    <td>
                      <span className="admin-cell-muted">
                        {formatDate(user.createdAt)}
                      </span>
                    </td>
                    <td>
                      <div className="admin-action-btns">
                        <button
                          className="btn btn-ghost btn-sm"
                          onClick={() => toggleStatus(user)}
                          title={user.enabled ? "Disable" : "Enable"}
                        >
                          {user.enabled ? (
                            <UserX size={16} color="var(--warning)" />
                          ) : (
                            <UserCheck size={16} color="var(--primary)" />
                          )}
                        </button>
                        <button
                          className="btn btn-ghost btn-sm"
                          onClick={() => deleteUser(user)}
                          title="Delete"
                        >
                          <Trash2 size={16} color="var(--danger)" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
