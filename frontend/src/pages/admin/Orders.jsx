import { useState, useEffect, useCallback } from "react";
import { Link } from "react-router-dom";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { adminOrderApi } from "../../api";
import { StatusBadge, formatPrice, formatDate } from "../../components/Shared";
import toast from "react-hot-toast";

const STATUSES = [
  "ALL",
  "PENDING",
  "PROCESSING",
  "READY_TO_CLAIM",
  "COMPLETED",
  "REJECTED",
];

export default function AdminOrders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeStatus, setActiveStatus] = useState("ALL");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const pageSize = 20;

  useEffect(() => {
    setPage(0);
  }, [activeStatus]);

  const loadOrders = useCallback(async () => {
    setLoading(true);
    try {
      const status = activeStatus === "ALL" ? null : activeStatus;
      const res = await adminOrderApi.getOrders(status, page, pageSize);
      const data = res.data.data;
      setOrders(data.content || data);
      setTotalPages(data.totalPages || 1);
    } catch {
      toast.error("Failed to load orders");
    } finally {
      setLoading(false);
    }
  }, [activeStatus, page, pageSize]);

  useEffect(() => {
    loadOrders();
  }, [loadOrders]);

  return (
    <div>
      <div className="page-header">
        <h1>Manage Orders</h1>
      </div>

      <div className="tabs" style={{ marginBottom: 20, flexWrap: "wrap" }}>
        {STATUSES.map((s) => (
          <button
            key={s}
            className={`tab ${activeStatus === s ? "active" : ""}`}
            onClick={() => setActiveStatus(s)}
          >
            {s === "READY_TO_CLAIM"
              ? "Ready"
              : s.charAt(0) + s.slice(1).toLowerCase()}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="spinner-wrap">
          <div className="spinner" />
        </div>
      ) : orders.length === 0 ? (
        <div className="empty-state">
          <h3>No orders found</h3>
          <p>No orders match the selected filter</p>
        </div>
      ) : (
        <div className="card">
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>Order #</th>
                  <th>Customer</th>
                  <th>Date</th>
                  <th>Items</th>
                  <th>Total</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {orders.map((order) => (
                  <tr key={order.id}>
                    <td>
                      <strong>{order.orderNumber}</strong>
                    </td>
                    <td>{order.customerName || "—"}</td>
                    <td>{formatDate(order.createdAt)}</td>
                    <td>{order.totalItems}</td>
                    <td>{formatPrice(order.totalAmount)}</td>
                    <td>
                      <StatusBadge status={order.status} />
                    </td>
                    <td>
                      <Link
                        to={`/admin/orders/${order.id}`}
                        className="btn btn-outline btn-sm"
                      >
                        Manage
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {totalPages > 1 && (
        <div className="pagination">
          <button
            className="btn btn-outline btn-sm"
            disabled={page === 0}
            onClick={() => setPage((p) => p - 1)}
          >
            <ChevronLeft size={14} /> Prev
          </button>
          <span>
            Page {page + 1} of {totalPages}
          </span>
          <button
            className="btn btn-outline btn-sm"
            disabled={page >= totalPages - 1}
            onClick={() => setPage((p) => p + 1)}
          >
            Next <ChevronRight size={14} />
          </button>
        </div>
      )}
    </div>
  );
}
