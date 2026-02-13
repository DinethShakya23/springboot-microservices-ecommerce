export function StatusBadge({ status }) {
  const map = {
    PENDING: "badge-pending",
    PROCESSING: "badge-processing",
    READY_TO_CLAIM: "badge-ready",
    COMPLETED: "badge-completed",
    REJECTED: "badge-rejected",
  };
  const label = {
    PENDING: "Pending",
    PROCESSING: "Processing",
    READY_TO_CLAIM: "Ready",
    COMPLETED: "Completed",
    REJECTED: "Rejected",
  };
  return (
    <span className={`badge ${map[status] || ""}`}>
      {label[status] || status}
    </span>
  );
}

export function formatPrice(amount) {
  return `Rs. ${Number(amount || 0).toFixed(2)}`;
}

export function formatDate(ts) {
  if (!ts) return "-";
  return new Date(ts).toLocaleString("en-US", {
    month: "short",
    day: "numeric",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

export function formatRelativeTime(ts) {
  if (!ts) return "";
  const d = new Date(ts);
  const now = new Date();
  const diff = (now - d) / 1000;
  if (diff < 60) return "Just now";
  if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
  if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
  if (diff < 172800) return "Yesterday";
  return d.toLocaleDateString();
}
