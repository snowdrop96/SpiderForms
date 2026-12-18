
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import './StudentLayout.css'

function StudentLayout() {
  const navigate = useNavigate()

  function handleLogout() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')

    navigate('/login', { replace: true })
  }

  return (
    <div className="student-layout">

      <aside className="sidebar">
        <h2 className="sidebar-logo">SpiderForms</h2>

        <nav className="sidebar-nav">
          <NavLink
            to="/student/dashboard"
            className={({ isActive }) =>
              isActive ? 'nav-item active' : 'nav-item'
            }
          >
            Dashboard
          </NavLink>

          <NavLink
            to="/student/forms"
            className={({ isActive }) =>
              isActive ? 'nav-item active' : 'nav-item'
            }
          >
            Available Forms
          </NavLink>

          <NavLink
            to="/student/submissions"
            className={({ isActive }) =>
              isActive ? 'nav-item active' : 'nav-item'
            }
          >
            My Submissions
          </NavLink>
        </nav>

        <div className="sidebar-bottom">
          <button
            type="button"
            className="nav-item"
            onClick={handleLogout}
          >
            Logout
          </button>
        </div>
      </aside>

      <main className="dashboard-main">
        <Outlet />
      </main>

    </div>
  )
}

export default StudentLayout
