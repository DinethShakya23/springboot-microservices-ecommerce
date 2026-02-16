import { Activity, Trash2 } from "lucide-react";
import { useActivityLog } from "../../context/useActivityLog";

export default function ActivityLog() {
  const { activityLog, clearLog } = useActivityLog();

  return (
    <div className="admin-page">
      <div className="admin-page-header">
        <div>
          <h1>Activity Log</h1>
          <p className="admin-page-subtitle">
            Real-time tracking of all order activities
          </p>
        </div>
        {activityLog.length > 0 && (
          <button className="btn btn-outline btn-sm" onClick={clearLog}>
            <Trash2 size={14} /> Clear Log
          </button>
        )}
      </div>

      <div className="admin-card">
        <div
          className="admin-card-body"
          style={{
            padding: 0,
            maxHeight: "calc(100vh - 200px)",
            overflowY: "auto",
          }}
        >
          {activityLog.length === 0 ? (
            <div className="empty-state" style={{ padding: 64 }}>
              <Activity size={40} />
              <h3>No activity yet</h3>
              <p>Order updates will appear here in real-time as they happen.</p>
            </div>
          ) : (
            <div style={{ display: "flex", flexDirection: "column" }}>
              {activityLog.map((entry) => (
                <div
                  key={entry.id}
                  style={{
                    display: "flex",
                    alignItems: "center",
                    gap: 14,
                    padding: "14px 20px",
                    borderBottom: "1px solid var(--border-color, #e5e7eb)",
                    fontSize: 14,
                    animation: "fadeIn 0.3s ease",
                  }}
                >
                  <div
                    style={{
                      width: 10,
                      height: 10,
                      borderRadius: "50%",
                      flexShrink: 0,
                      background:
                        entry.icon === "new"
                          ? "#3b82f6"
                          : entry.icon === "rejected"
                            ? "#ef4444"
                            : "#f59e0b",
                    }}
                  />
                  <span
                    style={{
                      color: "var(--text-muted, #6b7280)",
                      fontSize: 13,
                      minWidth: 80,
                      flexShrink: 0,
                      fontFamily: "monospace",
                    }}
                  >
                    {entry.time}
                  </span>
                  <span
                    style={{
                      fontSize: 11,
                      fontWeight: 600,
                      textTransform: "uppercase",
                      letterSpacing: "0.03em",
                      padding: "2px 8px",
                      borderRadius: 4,
                      flexShrink: 0,
                      background:
                        entry.type === "ORDER_CREATED"
                          ? "#eff6ff"
                          : entry.type === "ORDER_REJECTED"
                            ? "#fef2f2"
                            : "#fffbeb",
                      color:
                        entry.type === "ORDER_CREATED"
                          ? "#3b82f6"
                          : entry.type === "ORDER_REJECTED"
                            ? "#ef4444"
                            : "#d97706",
                    }}
                  >
                    {entry.type === "ORDER_CREATED"
                      ? "New Order"
                      : entry.type === "ORDER_REJECTED"
                        ? "Rejected"
                        : "Status Change"}
                  </span>
                  <span style={{ flex: 1 }}>{entry.message}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
