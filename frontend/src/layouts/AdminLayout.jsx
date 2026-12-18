
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import './AdminLayout.css'

function AdminLayout() {
  const navigate = useNavigate()

  function handleLogout() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')

    navigate('/login', { replace: true })
  }

  return (
    <div className="admin-layout">

      <aside className="admin-sidebar">

        <div>
          <h2>SpiderForms</h2>
          <p className="admin-sidebar-subtitle">Admin Panel</p>

          <nav className="admin-navigation">

            <NavLink
              to="/admin/dashboard"
              className={({ isActive }) =>
                isActive ? 'admin-nav-item active' : 'admin-nav-item'
              }
            >
              Dashboard
            </NavLink>

            <NavLink
              to="/admin/offices"
              className={({ isActive }) =>
                isActive ? 'admin-nav-item active' : 'admin-nav-item'
              }
            >
              Manage Offices
            </NavLink>

            <NavLink
              to="/admin/users"
              className={({ isActive }) =>
                isActive ? 'admin-nav-item active' : 'admin-nav-item'
              }
            >
              Manage Users
            </NavLink>

          </nav>
        </div>

        <div className="admin-sidebar-bottom">
          <button
            type="button"
            className="admin-nav-item admin-logout-button"
            onClick={handleLogout}
          >
            Logout
          </button>
        </div>

      </aside>

      <main className="admin-main">
        <Outlet />
      </main>

    </div>
  )
}

export default AdminLayout
