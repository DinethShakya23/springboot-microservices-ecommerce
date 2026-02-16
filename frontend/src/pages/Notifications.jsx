import { useState, useEffect, useCallback } from "react";
import {
  Bell,
  BellOff,
  Check,
  CheckCheck,
  ChevronLeft,
  ChevronRight,
  RefreshCw,
} from "lucide-react";
import { notificationApi } from "../api";
import { formatRelativeTime } from "../components/Shared";
import toast from "react-hot-toast";

const PAGE_SIZE = 15;

export default function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const loadNotifications = useCallback(
    async (p = page) => {
      setLoading(true);
      try {
        const res = await notificationApi.getNotifications(p, PAGE_SIZE);
        const pageData = res.data.data;
        setNotifications(pageData?.content || []);
        setTotalPages(pageData?.totalPages || 0);
        setTotalElements(pageData?.totalElements || 0);
      } catch {
        toast.error("Failed to load notifications");
      } finally {
        setLoading(false);
      }
    },
    [page],
  );

  useEffect(() => {
    loadNotifications(page);
  }, [page, loadNotifications]);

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

  if (loading && notifications.length === 0)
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
          {totalElements > 0 && (
            <span
              className="badge badge-info"
              style={{ fontSize: 14, verticalAlign: "middle" }}
            >
              {totalElements} total
            </span>
          )}
        </h1>
        <div style={{ display: "flex", gap: 8 }}>
          <button
            className="btn btn-outline btn-sm"
            onClick={() => loadNotifications(page)}
            title="Refresh"
          >
            <RefreshCw size={14} />
          </button>
          {unreadCount > 0 && (
            <button className="btn btn-outline btn-sm" onClick={markAllRead}>
              <CheckCheck size={14} /> Mark all as read
            </button>
          )}
        </div>
      </div>

      {notifications.length === 0 ? (
        <div className="empty-state">
          <BellOff size={64} />
          <h3>No notifications</h3>
          <p>You'll be notified about your order updates here</p>
        </div>
      ) : (
        <>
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

          {totalPages > 1 && (
            <div
              style={{
                display: "flex",
                justifyContent: "center",
                alignItems: "center",
                gap: 12,
                marginTop: 16,
              }}
            >
              <button
                className="btn btn-outline btn-sm"
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                disabled={page === 0}
              >
                <ChevronLeft size={14} /> Previous
              </button>
              <span style={{ fontSize: 14, color: "var(--text-secondary)" }}>
                Page {page + 1} of {totalPages}
              </span>
              <button
                className="btn btn-outline btn-sm"
                onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                disabled={page >= totalPages - 1}
              >
                Next <ChevronRight size={14} />
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
