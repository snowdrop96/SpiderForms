
import { useState, useEffect } from 'react'
import {
  Routes,
  Route,
  Navigate,
  useNavigate,
  useLocation,
  Link
} from 'react-router-dom'

import './App.css'
import API_BASE_URL from './services/api'

// Student pages
import StudentDashboard from './pages/StudentDashboard'
import AvailableForms from './pages/AvailableForms'
import MySubmissions from './pages/MySubmissions'
import SubmissionHistory from './pages/SubmissionHistory'
import StudentLayout from './layouts/StudentLayout'
import FormDetails from './pages/FormDetails'
import ApplicationForm from './pages/ApplicationForm'
import SubmissionSuccess from './pages/SubmissionSuccess'
import SubmissionDetails from './pages/SubmissionDetails'
import CorrectionForm from './pages/CorrectionForm'
import StudentRegistration from './pages/StudentRegistration'

// Office pages
import OfficeLayout from './layouts/OfficeLayout'
import OfficeDashboard from './pages/OfficeDashboard'
import PendingSubmissions from './pages/PendingSubmissions'
import SubmissionReview from './pages/SubmissionReview'
import ManageForms from './pages/ManageForms'
import CreateForm from './pages/CreateForm'

// Admin pages
import AdminLayout from './layouts/AdminLayout'
import AdminDashboard from './pages/AdminDashboard'
import ManageOffices from './pages/ManageOffices'
import ManageUsers from './pages/ManageUsers'

import FormSubmissions from './pages/FormSubmissions'
import OfficeSubmissionHistory from './pages/OfficeSubmissionHistory'
import OfficeProfile from './pages/OfficeProfile'

function App() {
  const navigate = useNavigate()
  const location = useLocation()

  const [loginId, setLoginId] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  // Clear login fields whenever the login page is opened
  useEffect(() => {
    if (location.pathname === '/login') {
      setLoginId('')
      setPassword('')
      setError('')
      setShowPassword(false)
    }
  }, [location.pathname])

  async function handleLogin(e) {
    e.preventDefault()

    setError('')
    setLoading(true)

    try {
      const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          loginId: loginId.trim(),
          password: password
        })
      })

      const data = await response.json()

      if (!response.ok) {
        throw new Error(
          typeof data === 'string'
            ? data
            : data.message || 'Invalid Login ID or Password'
        )
      }

      // Save login information
      localStorage.setItem('token', data.token)

      localStorage.setItem('user', JSON.stringify({
        loginId: data.loginId,
        name: data.name,
        role: data.role
      }))

      // Navigate according to the user's role
      if (data.role === 'STUDENT') {
        navigate('/student/dashboard')
      } else if (data.role === 'OFFICE') {
        navigate('/office/dashboard')
      } else if (data.role === 'ADMIN') {
        navigate('/admin/dashboard')
      } else {
        throw new Error('Unknown user role')
      }

    } catch (err) {
      setError(err.message || 'Unable to connect to the server')
    } finally {
      setLoading(false)
    }
  }

  return (
    <Routes>

      {/* Login */}
      <Route
        path="/login"
        element={
          <div className="login-container">
            <div className="login-card">

              <h1>SpiderForms</h1>
              <p>Sign in to your account</p>

              <form onSubmit={handleLogin}>

                {error && (
                  <p className="error-message">{error}</p>
                )}

                <div className="form-group">
                  <label htmlFor="loginId">Login ID</label>

                  <input
                    id="loginId"
                    type="text"
                    placeholder="Enter your login ID"
                    value={loginId}
                    onChange={(event) => {
                      setLoginId(event.target.value)
                      setError('')
                    }}
                    required
                  />
                </div>

                <div className="form-group">
                  <label htmlFor="password">Password</label>

                  <div className="password-container">
                    <input
                      id="password"
                      type={showPassword ? 'text' : 'password'}
                      placeholder="Enter your password"
                      value={password}
                      onChange={(event) => {
                        setPassword(event.target.value)
                        setError('')
                      }}
                      required
                    />

                    <button
                      type="button"
                      className="toggle-password"
                      onClick={() => setShowPassword(!showPassword)}
                    >
                      {showPassword ? 'Hide' : 'Show'}
                    </button>
                  </div>
                </div>

                <button
                  type="submit"
                  disabled={loading || !loginId.trim() || !password.trim()}
                >
                  {loading ? 'Logging in...' : 'Login'}
                </button>

              </form>

              <div className="register-prompt">
                <span>Don't have an account?</span>
                <Link to="/register">Register here</Link>
              </div>

            </div>
          </div>
        }
      />

      {/* Student Registration */}
      <Route
        path="/register"
        element={<StudentRegistration />}
      />

      {/* Student Routes */}
      <Route path="/student" element={<StudentLayout />}>
        <Route path="dashboard" element={<StudentDashboard />} />
        <Route path="forms" element={<AvailableForms />} />
        <Route path="forms/details" element={<FormDetails />} />
        <Route path="forms/apply" element={<ApplicationForm />} />
        <Route
          path="forms/submission-success"
          element={<SubmissionSuccess />}
        />
        <Route path="submissions" element={<MySubmissions />} />

        <Route
          path="submissions/history/:submissionId"
          element={<SubmissionHistory />}
        />

        <Route
          path="submissions/details/:submissionId"
          element={<SubmissionDetails />}
        />

        <Route
          path="submissions/correct/:submissionId"
          element={<CorrectionForm />}
        />
      </Route>

      {/* Office Routes */}
      <Route path="/office" element={<OfficeLayout />}>
        <Route path="dashboard" element={<OfficeDashboard />} />
        <Route path="submissions" element={<PendingSubmissions />} />
        <Route path="profile" element={<OfficeProfile />} />

        <Route
          path="submissions/review/:submissionId"
          element={<SubmissionReview />}
        />

        <Route path="forms" element={<ManageForms />} />
        <Route path="forms/create" element={<CreateForm />} />
        <Route
            path="forms/:formId/submissions"
            element={<FormSubmissions />}
        />
        <Route
          path="submissions/history/:submissionId"
          element={<OfficeSubmissionHistory />}
        />

      </Route>

      {/* Admin Routes */}
      <Route path="/admin" element={<AdminLayout />}>
        <Route
          index
          element={<Navigate to="dashboard" replace />}
        />

        <Route path="dashboard" element={<AdminDashboard />} />
        <Route path="offices" element={<ManageOffices />} />
        <Route path="users" element={<ManageUsers />} />
      </Route>

      {/* Default Route */}
      <Route
        path="*"
        element={<Navigate to="/login" replace />}
      />

    </Routes>
  )
}

export default App
