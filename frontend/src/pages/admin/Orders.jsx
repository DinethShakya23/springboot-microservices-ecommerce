import { useState, useEffect, useCallback } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { ChevronLeft, ChevronRight, Package, RefreshCw } from "lucide-react";
import { adminOrderApi } from "../../api";
import { StatusBadge, formatPrice, formatDate } from "../../components/Shared";
import toast from "react-hot-toast";

const STATUSES = [
  { key: "ALL", label: "All Orders" },
  { key: "PENDING", label: "Pending" },
  { key: "PROCESSING", label: "Processing" },
  { key: "READY_TO_CLAIM", label: "Ready" },
  { key: "COMPLETED", label: "Completed" },
  { key: "REJECTED", label: "Rejected" },
];

export default function AdminOrders() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const pageSize = 15;

  const activeStatus = searchParams.get("status") || "ALL";

  const setActiveStatus = (s) => {
    setPage(0);
    if (s === "ALL") {
      setSearchParams({});
    } else {
      setSearchParams({ status: s });
    }
  };

  const loadOrders = useCallback(async () => {
    setLoading(true);
    try {
      const status = activeStatus === "ALL" ? null : activeStatus;
      const res = await adminOrderApi.getOrders(status, page, pageSize);
      const data = res.data.data;
      setOrders(data.content || data);
      setTotalPages(data.totalPages || 1);
      setTotalElements(data.totalElements || 0);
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
    <div className="admin-page">
      <div className="admin-page-header">
        <div>
          <h1>Orders</h1>
          <p className="admin-page-subtitle">
            {totalElements} total order{totalElements !== 1 ? "s" : ""}
          </p>
        </div>
        <button className="btn btn-outline btn-sm" onClick={loadOrders}>
          <RefreshCw size={14} /> Refresh
        </button>
      </div>

      {/* Status filter tabs */}
      <div className="admin-filter-bar">
        {STATUSES.map((s) => (
          <button
            key={s.key}
            className={`admin-filter-tab ${activeStatus === s.key ? "active" : ""}`}
            onClick={() => setActiveStatus(s.key)}
          >
            {s.label}
          </button>
        ))}
      </div>

      {/* Orders Table */}
      {loading ? (
        <div className="spinner-wrap">
          <div className="spinner" />
        </div>
      ) : orders.length === 0 ? (
        <div className="admin-card">
          <div className="empty-state" style={{ padding: 48 }}>
            <Package size={40} />
            <h3>No orders found</h3>
            <p>No orders match the selected filter</p>
          </div>
        </div>
      ) : (
        <div className="admin-card">
          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Order</th>
                  <th>Customer</th>
                  <th>Date</th>
                  <th>Items</th>
                  <th>Total</th>
                  <th>Status</th>
                  <th style={{ width: 80 }}></th>
                </tr>
              </thead>
              <tbody>
                {orders.map((order) => (
                  <tr key={order.id}>
                    <td>
                      <span className="admin-order-id">
                        #{order.orderNumber}
                      </span>
                    </td>
                    <td>
                      <span className="admin-cell-text">
                        {order.customerName || "—"}
                      </span>
                    </td>
                    <td>
                      <span className="admin-cell-muted">
                        {formatDate(order.createdAt)}
                      </span>
                    </td>
                    <td>{order.totalItems}</td>
                    <td>
                      <strong>{formatPrice(order.totalAmount)}</strong>
                    </td>
                    <td>
                      <StatusBadge status={order.status} />
                    </td>
                    <td>
                      <Link
                        to={`/admin/orders/${order.id}`}
                        className="btn btn-primary btn-sm"
                      >
                        View
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="admin-pagination">
          <span className="admin-pagination-info">
            Page {page + 1} of {totalPages}
          </span>
          <div className="admin-pagination-btns">
            <button
              className="btn btn-outline btn-sm"
              disabled={page === 0}
              onClick={() => setPage((p) => p - 1)}
            >
              <ChevronLeft size={14} /> Prev
            </button>
            <button
              className="btn btn-outline btn-sm"
              disabled={page >= totalPages - 1}
              onClick={() => setPage((p) => p + 1)}
            >
              Next <ChevronRight size={14} />
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
