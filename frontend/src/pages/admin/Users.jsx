import { useState, useEffect } from "react";
import { Shield, ShieldOff, Trash2, UserCheck, UserX } from "lucide-react";
import { adminUserApi } from "../../api";
import { formatDate } from "../../components/Shared";
import toast from "react-hot-toast";

export default function AdminUsers() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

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

  const toggleRole = async (user) => {
    const newRole = user.role === "ADMIN" ? "CUSTOMER" : "ADMIN";
    if (!window.confirm(`Change ${user.username}'s role to ${newRole}?`))
      return;
    try {
      await adminUserApi.updateRole(user.id, newRole);
      toast.success(`Role updated to ${newRole}`);
      loadUsers();
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to update role");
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

  if (loading)
    return (
      <div className="spinner-wrap">
        <div className="spinner" />
      </div>
    );

  return (
    <div>
      <div className="page-header">
        <h1>Manage Users</h1>
      </div>

      {users.length === 0 ? (
        <div className="empty-state">
          <h3>No users found</h3>
        </div>
      ) : (
        <div className="card">
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Username</th>
                  <th>Email</th>
                  <th>Name</th>
                  <th>Role</th>
                  <th>Status</th>
                  <th>Created</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {users.map((user) => (
                  <tr key={user.id}>
                    <td>{user.id}</td>
                    <td>
                      <strong>{user.username}</strong>
                    </td>
                    <td>{user.email}</td>
                    <td>
                      {user.firstName} {user.lastName}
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
                    <td>{formatDate(user.createdAt)}</td>
                    <td>
                      <div style={{ display: "flex", gap: 4 }}>
                        <button
                          className="btn btn-ghost btn-sm"
                          onClick={() => toggleRole(user)}
                          title={
                            user.role === "ADMIN"
                              ? "Demote to Customer"
                              : "Promote to Admin"
                          }
                        >
                          {user.role === "ADMIN" ? (
                            <ShieldOff size={16} />
                          ) : (
                            <Shield size={16} />
                          )}
                        </button>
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
