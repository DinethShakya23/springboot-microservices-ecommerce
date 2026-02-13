import { useState, useEffect } from "react";
import { Bell, BellOff, Check, CheckCheck } from "lucide-react";
import { notificationApi } from "../api";
import { formatRelativeTime } from "../components/Shared";
import toast from "react-hot-toast";

export default function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadNotifications();
  }, []);

  const loadNotifications = async () => {
    setLoading(true);
    try {
      const res = await notificationApi.getNotifications();
      setNotifications(res.data.data || []);
    } catch {
      toast.error("Failed to load notifications");
    } finally {
      setLoading(false);
    }
  };

  const markAsRead = async (id) => {
    try {
      await notificationApi.markAsRead(id);
      setNotifications((prev) =>
        prev.map((n) => (n.id === id ? { ...n, read: true } : n)),
      );
    } catch {
      toast.error("Failed to update");
    }
  };

  const markAllRead = async () => {
    try {
      await notificationApi.markAllAsRead();
      setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
      toast.success("All marked as read");
    } catch {
      toast.error("Failed to update");
    }
  };

  const unreadCount = notifications.filter((n) => !n.read).length;

  if (loading)
    return (
      <div className="spinner-wrap">
        <div className="spinner" />
      </div>
    );

  return (
    <div>
      <div className="page-header">
        <h1>
          Notifications{" "}
          {unreadCount > 0 && (
            <span
              className="badge badge-info"
              style={{ fontSize: 14, verticalAlign: "middle" }}
            >
              {unreadCount} unread
            </span>
          )}
        </h1>
        {unreadCount > 0 && (
          <button className="btn btn-outline btn-sm" onClick={markAllRead}>
            <CheckCheck size={14} /> Mark all as read
          </button>
        )}
      </div>

      {notifications.length === 0 ? (
        <div className="empty-state">
          <BellOff size={64} />
          <h3>No notifications</h3>
          <p>You'll be notified about your order updates here</p>
        </div>
      ) : (
        <div className="card">
          <div className="card-body" style={{ padding: 0 }}>
            {notifications.map((n) => (
              <div
                key={n.id}
                className={`notification-item ${n.read ? "" : "unread"}`}
                style={{
                  padding: "16px 20px",
                  borderBottom: "1px solid var(--border)",
                  display: "flex",
                  alignItems: "flex-start",
                  gap: 12,
                }}
              >
                <div style={{ marginTop: 2 }}>
                  <Bell
                    size={18}
                    color={n.read ? "var(--text-muted)" : "var(--primary)"}
                  />
                </div>
                <div style={{ flex: 1 }}>
                  <div
                    style={{
                      display: "flex",
                      justifyContent: "space-between",
                      alignItems: "flex-start",
                      gap: 12,
                    }}
                  >
                    <strong
                      style={{
                        color: n.read ? "var(--text-muted)" : "var(--text)",
                      }}
                    >
                      {n.title}
                    </strong>
                    <span
                      style={{
                        fontSize: 12,
                        color: "var(--text-muted)",
                        whiteSpace: "nowrap",
                      }}
                    >
                      {formatRelativeTime(n.createdAt)}
                    </span>
                  </div>
                  <p
                    style={{
                      margin: "4px 0 0",
                      fontSize: 14,
                      color: "var(--text-secondary)",
                    }}
                  >
                    {n.message}
                  </p>
                  {n.orderNumber && (
                    <span
                      style={{
                        fontSize: 12,
                        color: "var(--text-muted)",
                        marginTop: 4,
                        display: "inline-block",
                      }}
                    >
                      Order: #{n.orderNumber}
                    </span>
                  )}
                </div>
                {!n.read && (
                  <button
                    className="btn btn-ghost btn-sm"
                    onClick={() => markAsRead(n.id)}
                    title="Mark as read"
                  >
                    <Check size={16} />
                  </button>
                )}
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
