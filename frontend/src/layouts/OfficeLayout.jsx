
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import './OfficeLayout.css'

function OfficeLayout() {
  const navigate = useNavigate()

  function handleLogout() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')

    navigate('/login', { replace: true })
  }

  return (
    <div className="office-layout">
      <aside className="office-sidebar">

        <h2 className="office-logo">SpiderForms</h2>

        <nav className="office-sidebar-nav">
          <NavLink
            to="/office/dashboard"
            className={({ isActive }) =>
              isActive ? 'office-nav-item active' : 'office-nav-item'
            }
          >
            Dashboard
          </NavLink>

          <NavLink
            to="/office/submissions"
            className={({ isActive }) =>
              isActive ? 'office-nav-item active' : 'office-nav-item'
            }
          >
            Pending Submissions
          </NavLink>

         <NavLink
           to="/office/forms"
           end
           className={({ isActive }) =>
             isActive ? 'office-nav-item active' : 'office-nav-item'
           }
         >
           Manage Forms
         </NavLink>

          <NavLink
            to="/office/forms/create"
            className={({ isActive }) =>
              isActive ? 'office-nav-item active' : 'office-nav-item'
            }
          >
            Create Form
          </NavLink>

          <NavLink
            to="/office/profile"
            className={({ isActive }) =>
              isActive ? 'office-nav-item active' : 'office-nav-item'
            }
          >
            Profile
          </NavLink>
        </nav>

        <div className="office-sidebar-bottom">
          <button
            type="button"
            className="office-nav-item"
            onClick={handleLogout}
          >
            Logout
          </button>
        </div>

      </aside>

      <main className="office-main">
        <Outlet />
      </main>
    </div>
  )
}

export default OfficeLayout
