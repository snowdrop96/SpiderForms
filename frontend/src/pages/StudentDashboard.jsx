
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './StudentDashboard.css'

function StudentDashboard() {
  const [forms, setForms] = useState([])
  const [submissions, setSubmissions] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchDashboardData() {
      try {
        const token = localStorage.getItem('token')
        const headers = {
          Authorization: `Bearer ${token}`
        }

        const [formsResponse, submissionsResponse] = await Promise.all([
          fetch(`${API_BASE_URL}/api/forms/available`, { headers }),
          fetch(`${API_BASE_URL}/api/submissions/student`, { headers })
        ])

        if (!formsResponse.ok || !submissionsResponse.ok) {
          throw new Error('Unable to load dashboard information')
        }

        const formsData = await formsResponse.json()
        const submissionsData = await submissionsResponse.json()

        setForms(formsData)
        setSubmissions(submissionsData)

      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    fetchDashboardData()
  }, [])

  function formatDate(date) {
    if (!date) return '-'

    return new Date(date).toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric'
    })
  }

  function getStatusClass(status) {
    switch (status?.toUpperCase()) {
      case 'PENDING':
        return 'pending'
      case 'COMPLETED':
      case 'APPROVED':
        return 'approved'
      case 'REJECTED':
        return 'rejected'
      case 'CORRECTION_REQUIRED':
      case 'REQUEST_CORRECTION':
        return 'correction'
      default:
        return ''
    }
  }

  const pendingCount = submissions.filter(
    item => item.status?.toUpperCase() === 'PENDING'
  ).length

  const approvedCount = submissions.filter(
    item => ['COMPLETED', 'APPROVED'].includes(item.status?.toUpperCase())
  ).length

  const recentSubmissions = [...submissions]
    .sort((a, b) => new Date(b.submittedAt) - new Date(a.submittedAt))
    .slice(0, 5)

  if (loading) {
    return <div className="dashboard-content">Loading dashboard...</div>
  }

  if (error) {
    return <div className="dashboard-content dashboard-error">{error}</div>
  }

  return (
    <div className="dashboard-content">

      <h1>Student Dashboard</h1>
      <p>Welcome to your student portal!</p>

      <div className="dashboard-cards">

        <Link to="/student/forms" className="dashboard-card">
          <h3>Available Forms</h3>
          <h2>{forms.length}</h2>
          <p>Forms available to submit</p>
        </Link>

        <Link to="/student/submissions" className="dashboard-card">
          <h3>My Submissions</h3>
          <h2>{submissions.length}</h2>
          <p>Total submitted forms</p>
        </Link>

        <Link to="/student/submissions" className="dashboard-card">
          <h3>Pending Approvals</h3>
          <h2>{pendingCount}</h2>
          <p>Waiting for office approval</p>
        </Link>

        <Link to="/student/submissions" className="dashboard-card">
          <h3>Approved Applications</h3>
          <h2>{approvedCount}</h2>
          <p>Successfully approved forms</p>
        </Link>

      </div>

      <div className="recent-submissions">

        <h2>Recent Submissions</h2>

        {recentSubmissions.length === 0 ? (
          <p className="empty-submissions">
            You haven't submitted any applications yet.
          </p>
        ) : (
          <div className="recent-submissions-list">

            {recentSubmissions.map(submission => (
              <div className="recent-submission-item" key={submission.submissionId}>

                <div className="recent-submission-info">
                  <h3>{submission.formTitle}</h3>
                  <p>Submitted on: {formatDate(submission.submittedAt)}</p>
                </div>

                <div className="recent-submission-actions">
                  <span className={`status-badge ${getStatusClass(submission.status)}`}>
                    {submission.status?.replaceAll('_', ' ')}
                  </span>

                  <Link
                    to={`/student/submissions/details/${submission.submissionId}`}
                  >
                    View Details
                  </Link>
                </div>

              </div>
            ))}

          </div>
        )}

        <Link to="/student/submissions" className="view-all-submissions">
          View All Submissions →
        </Link>

      </div>

    </div>
  )
}

export default StudentDashboard
