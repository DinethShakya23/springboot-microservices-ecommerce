import { NavLink, Outlet, useNavigate } from "react-router-dom";
import {
  LayoutDashboard,
  Package,
  Users,
  Bell,
  LogOut,
  Leaf,
  ChevronLeft,
  ChevronRight,
  Activity,
} from "lucide-react";
import { useState, useEffect } from "react";
import { useAuth } from "../context/AuthContext";
import { ActivityLogProvider } from "../context/ActivityLogContext";
import { notificationApi } from "../api";

const NAV_ITEMS = [
  { to: "/admin", icon: LayoutDashboard, label: "Dashboard", end: true },
  { to: "/admin/orders", icon: Package, label: "Orders" },
  { to: "/admin/users", icon: Users, label: "Users" },
  { to: "/admin/activity", icon: Activity, label: "Activity Log" },
  { to: "/admin/notifications", icon: Bell, label: "Notifications" },
];

export default function AdminLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [collapsed, setCollapsed] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);

  useEffect(() => {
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
  }, []);

  const handleLogout = async () => {
    await logout();
    navigate("/login");
  };

  return (
    <ActivityLogProvider>
      <div className="admin-layout">
        <aside className={`admin-sidebar ${collapsed ? "collapsed" : ""}`}>
          <div className="admin-sidebar-header">
            <div className="admin-brand">
              <Leaf size={28} />
              {!collapsed && <span>Hansagiri</span>}
            </div>
            <button
              className="admin-collapse-btn"
              onClick={() => setCollapsed(!collapsed)}
              title={collapsed ? "Expand" : "Collapse"}
            >
              {collapsed ? (
                <ChevronRight size={16} />
              ) : (
                <ChevronLeft size={16} />
              )}
            </button>
          </div>

          {!collapsed && <div className="admin-sidebar-label">MAIN MENU</div>}

          <nav className="admin-nav">
            {NAV_ITEMS.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) =>
                  `admin-nav-item ${isActive ? "active" : ""}`
                }
                title={collapsed ? item.label : undefined}
              >
                <item.icon size={20} />
                {!collapsed && <span>{item.label}</span>}
                {item.label === "Notifications" && unreadCount > 0 && (
                  <span className="admin-nav-badge">{unreadCount}</span>
                )}
              </NavLink>
            ))}
          </nav>

          <div className="admin-sidebar-footer">
            <div className="admin-user-info">
              <div className="admin-user-avatar">
                {user?.firstName?.[0] || user?.username?.[0] || "A"}
              </div>
              {!collapsed && (
                <div className="admin-user-details">
                  <span className="admin-user-name">
                    {user?.firstName || user?.username}
                  </span>
                  <span className="admin-user-role">Administrator</span>
                </div>
              )}
            </div>
            <button
              className="admin-logout-btn"
              onClick={handleLogout}
              title="Logout"
            >
              <LogOut size={18} />
            </button>
          </div>
        </aside>

        <div className="admin-main">
          <Outlet />
        </div>
      </div>
    </ActivityLogProvider>
  );
}
