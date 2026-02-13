import { Link, NavLink, useNavigate } from "react-router-dom";
import { useState, useEffect, useRef } from "react";
import {
  ShoppingCart,
  Package,
  Bell,
  User,
  LogOut,
  Store,
  LayoutDashboard,
  ChevronDown,
  Users,
  Leaf,
} from "lucide-react";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";
import { notificationApi } from "../api";

export default function Navbar() {
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const { cartCount } = useCart();
  const navigate = useNavigate();
  const [showUserMenu, setShowUserMenu] = useState(false);
  const [showNotifPanel, setShowNotifPanel] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);
  const [notifications, setNotifications] = useState([]);
  const userMenuRef = useRef(null);
  const notifRef = useRef(null);

  useEffect(() => {
    if (!isAuthenticated) return;
    const fetchUnread = async () => {
      try {
        const res = await notificationApi.getUnreadCount();
        setUnreadCount(res.data.data?.unreadCount || 0);
      } catch {
        /* ignore */
      }
    };
    fetchUnread();
    const interval = setInterval(fetchUnread, 15000);
    return () => clearInterval(interval);
  }, [isAuthenticated]);

  useEffect(() => {
    const handleClick = (e) => {
      if (userMenuRef.current && !userMenuRef.current.contains(e.target))
        setShowUserMenu(false);
      if (notifRef.current && !notifRef.current.contains(e.target))
        setShowNotifPanel(false);
    };
    document.addEventListener("mousedown", handleClick);
    return () => document.removeEventListener("mousedown", handleClick);
  }, []);

  const handleNotifClick = async () => {
    if (showNotifPanel) {
      setShowNotifPanel(false);
      return;
    }
    try {
      const res = await notificationApi.getNotifications(0, 8);
      setNotifications(res.data.data?.content || []);
    } catch {
      /* ignore */
    }
    setShowNotifPanel(true);
  };

  const handleMarkAllRead = async () => {
    try {
      await notificationApi.markAllAsRead();
      setUnreadCount(0);
      setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
    } catch {
      /* ignore */
    }
  };

  const handleLogout = async () => {
    await logout();
    navigate("/login");
  };

  const formatTime = (ts) => {
    if (!ts) return "";
    const d = new Date(ts);
    const now = new Date();
    const diff = (now - d) / 1000;
    if (diff < 60) return "Just now";
    if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    return d.toLocaleDateString();
  };

  return (
    <nav className="navbar">
      <div className="navbar-inner">
        <Link to="/" className="navbar-brand">
          <Leaf size={24} />
          Hansagiri
        </Link>

        <div className="navbar-links">
          {!isAdmin && (
            <NavLink
              to="/products"
              className={({ isActive }) =>
                `nav-link ${isActive ? "active" : ""}`
              }
            >
              <Store size={18} />
              <span>Products</span>
            </NavLink>
          )}

          {isAuthenticated && (
            <>
              {!isAdmin && (
                <NavLink
                  to="/cart"
                  className={({ isActive }) =>
                    `nav-link ${isActive ? "active" : ""}`
                  }
                >
                  <ShoppingCart size={18} />
                  <span>Cart</span>
                  {cartCount > 0 && (
                    <span className="nav-badge">{cartCount}</span>
                  )}
                </NavLink>
              )}

              <NavLink
                to="/orders"
                className={({ isActive }) =>
                  `nav-link ${isActive ? "active" : ""}`
                }
              >
                <Package size={18} />
                <span>Orders</span>
              </NavLink>

              <div className="dropdown" ref={notifRef}>
                <button
                  className="nav-link"
                  onClick={handleNotifClick}
                  style={{
                    border: "none",
                    background: "none",
                    cursor: "pointer",
                  }}
                >
                  <Bell size={18} />
                  <span>Alerts</span>
                  {unreadCount > 0 && (
                    <span className="nav-badge">{unreadCount}</span>
                  )}
                </button>

                {showNotifPanel && (
                  <div className="notification-panel">
                    <div className="notification-panel-header">
                      <h3>Notifications</h3>
                      {unreadCount > 0 && (
                        <button
                          className="btn btn-ghost btn-sm"
                          onClick={handleMarkAllRead}
                        >
                          Mark all read
                        </button>
                      )}
                    </div>
                    <div className="notification-panel-body">
                      {notifications.length === 0 ? (
                        <div
                          className="empty-state"
                          style={{ padding: "24px" }}
                        >
                          <Bell size={32} />
                          <p>No notifications yet</p>
                        </div>
                      ) : (
                        notifications.map((n) => (
                          <div
                            key={n.id}
                            className={`notification-item ${!n.read ? "unread" : ""}`}
                            onClick={() => {
                              setShowNotifPanel(false);
                              navigate("/notifications");
                            }}
                          >
                            <div className="notification-content">
                              <h4>{n.title}</h4>
                              <p>{n.message}</p>
                              <span className="notification-time">
                                {formatTime(n.createdAt)}
                              </span>
                            </div>
                          </div>
                        ))
                      )}
                    </div>
                    {notifications.length > 0 && (
                      <div
                        style={{
                          padding: "8px 16px",
                          borderTop: "1px solid var(--gray-200)",
                          textAlign: "center",
                        }}
                      >
                        <Link
                          to="/notifications"
                          className="btn btn-ghost btn-sm btn-block"
                          onClick={() => setShowNotifPanel(false)}
                        >
                          View all notifications
                        </Link>
                      </div>
                    )}
                  </div>
                )}
              </div>

              {isAdmin && (
                <NavLink
                  to="/admin"
                  className={({ isActive }) =>
                    `nav-link ${isActive ? "active" : ""}`
                  }
                >
                  <LayoutDashboard size={18} />
                  <span>Admin</span>
                </NavLink>
              )}

              <div className="dropdown" ref={userMenuRef}>
                <button
                  className="user-menu-trigger"
                  onClick={() => setShowUserMenu(!showUserMenu)}
                >
                  <span className="user-avatar">
                    {user?.firstName?.[0] || user?.username?.[0] || "U"}
                  </span>
                  <span
                    style={{
                      maxWidth: 80,
                      overflow: "hidden",
                      textOverflow: "ellipsis",
                      whiteSpace: "nowrap",
                    }}
                  >
                    {user?.firstName || user?.username}
                  </span>
                  <ChevronDown size={14} />
                </button>

                {showUserMenu && (
                  <div className="dropdown-menu">
                    <Link
                      to="/profile"
                      className="dropdown-item"
                      onClick={() => setShowUserMenu(false)}
                    >
                      <User size={16} /> Profile
                    </Link>
                    <Link
                      to="/orders"
                      className="dropdown-item"
                      onClick={() => setShowUserMenu(false)}
                    >
                      <Package size={16} /> My Orders
                    </Link>
                    <div className="dropdown-divider" />
                    <button
                      className="dropdown-item"
                      onClick={handleLogout}
                      style={{ color: "var(--danger)" }}
                    >
                      <LogOut size={16} /> Logout
                    </button>
                  </div>
                )}
              </div>
            </>
          )}

          {!isAuthenticated && (
            <div style={{ display: "flex", gap: 8, marginLeft: 8 }}>
              <Link to="/login" className="btn btn-outline btn-sm">
                Login
              </Link>
              <Link to="/register" className="btn btn-primary btn-sm">
                Register
              </Link>
            </div>
          )}
        </div>
      </div>
    </nav>
  );
}
