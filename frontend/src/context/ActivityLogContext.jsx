import { createContext, useState, useEffect, useRef, useCallback } from "react";
import { Bell, XCircle } from "lucide-react";
import toast from "react-hot-toast";

const ActivityLogContext = createContext(null);
export { ActivityLogContext };

export function ActivityLogProvider({ children }) {
  const [activityLog, setActivityLog] = useState([]);
  const [liveOrders, setLiveOrders] = useState(null);
  const [liveStats, setLiveStats] = useState(null);
  const [sseConnected, setSseConnected] = useState(false);
  const isFirstEvent = useRef(true);

  const addLogEntry = useCallback((entry) => {
    setActivityLog((prev) => [entry, ...prev].slice(0, 100));
  }, []);

  const clearLog = useCallback(() => {
    setActivityLog([]);
  }, []);

  const handleSseData = useCallback(
    (data, isInitial = false) => {
      // Update live orders
      if (data.orders) {
        setLiveOrders(data.orders);
      }

      // Update live statistics
      if (data.statistics) {
        setLiveStats(data.statistics);
      }

      // Skip toast and log for initial SSE connection payload
      if (isInitial || data.eventType === "INITIAL") return;

      const now = new Date().toLocaleTimeString();

      if (data.eventType === "ORDER_CREATED") {
        toast(
          (t) => (
            <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
              <Bell size={20} style={{ color: "#3b82f6", flexShrink: 0 }} />
              <div>
                <strong>New Order!</strong>
                <p style={{ margin: 0, fontSize: 13 }}>
                  {data.customerName || "A customer"} placed order #
                  {data.orderNumber}
                </p>
              </div>
              <button
                onClick={() => toast.dismiss(t.id)}
                style={{
                  background: "none",
                  border: "none",
                  cursor: "pointer",
                  padding: 4,
                }}
              >
                <XCircle size={16} />
              </button>
            </div>
          ),
          {
            duration: 6000,
            style: {
              border: "1px solid #3b82f6",
              padding: "12px 16px",
              maxWidth: 400,
            },
          },
        );
        addLogEntry({
          id: Date.now(),
          time: now,
          type: "ORDER_CREATED",
          icon: "new",
          message: `New order #${data.orderNumber} by ${data.customerName || "Guest"}`,
        });
      } else if (data.eventType === "STATUS_CHANGED") {
        addLogEntry({
          id: Date.now(),
          time: now,
          type: "STATUS_CHANGED",
          icon: "status",
          message: `Order #${data.orderNumber} changed from ${data.previousStatus} → ${data.newStatus}`,
        });
      } else if (data.eventType === "ORDER_REJECTED") {
        addLogEntry({
          id: Date.now(),
          time: now,
          type: "ORDER_REJECTED",
          icon: "rejected",
          message: `Order #${data.orderNumber} rejected${data.rejectionReason ? `: ${data.rejectionReason}` : ""}`,
        });
      }
    },
    [addLogEntry],
  );

  // SSE connection - always active in admin layout
  useEffect(() => {
    if (!localStorage.getItem("accessToken")) return;

    let eventSource = null;
    let reconnectTimer = null;

    const connect = () => {
      const currentToken = localStorage.getItem("accessToken");
      if (!currentToken) return;

      eventSource = new EventSource(
        `/api/orders/admin/dashboard-stream?token=${encodeURIComponent(currentToken)}`,
      );

      eventSource.onopen = () => {
        console.log("SSE connection established");
        setSseConnected(true);
        isFirstEvent.current = true;
      };

      eventSource.addEventListener("dashboard-update", (event) => {
        try {
          const data = JSON.parse(event.data);
          handleSseData(data, isFirstEvent.current);
          isFirstEvent.current = false;
        } catch (error) {
          console.error("Error parsing SSE data:", error);
        }
      });

      eventSource.onerror = () => {
        console.warn("SSE connection lost. Reconnecting in 5s...");
        setSseConnected(false);
        eventSource.close();
        reconnectTimer = setTimeout(connect, 5000);
      };
    };

    connect();

    return () => {
      console.log("Closing SSE connection");
      if (reconnectTimer) clearTimeout(reconnectTimer);
      if (eventSource) eventSource.close();
      setSseConnected(false);
    };
  }, [handleSseData]);

  return (
    <ActivityLogContext.Provider
      value={{
        activityLog,
        liveOrders,
        liveStats,
        sseConnected,
        addLogEntry,
        clearLog,
      }}
    >
      {children}
    </ActivityLogContext.Provider>
  );
}
