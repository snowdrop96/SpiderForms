
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './PendingSubmissions.css'

function PendingSubmissions() {
  const [submissions, setSubmissions] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchPendingSubmissions() {
      try {
        const token = localStorage.getItem('token')

        const response = await fetch(
          `${API_BASE_URL}/api/submissions/office/submissions/pending`,
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )

        if (!response.ok) {
          throw new Error('Unable to load pending submissions')
        }

        const data = await response.json()
        setSubmissions(data)

      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    fetchPendingSubmissions()
  }, [])

  function formatDate(date) {
    if (!date) return '-'

    return new Date(date).toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric'
    })
  }

  if (loading) {
    return (
      <div className="pending-submissions-page">
        Loading pending submissions...
      </div>
    )
  }

  return (
    <div className="pending-submissions-page">

      <h1>Pending Submissions</h1>
      <p>Review applications assigned to your office.</p>

      {error && (
        <p className="pending-error">{error}</p>
      )}

      <div className="pending-table-container">

        <table>
          <thead>
            <tr>
              <th>Student Name</th>
              <th>Form Name</th>
              <th>Submission Date</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>

          <tbody>
            {submissions.length === 0 ? (
              <tr>
                <td colSpan="5" className="empty-pending">
                  No pending submissions available.
                </td>
              </tr>
            ) : (
              submissions.map(submission => (
                <tr key={submission.submissionId}>
                  <td>{submission.studentName || '-'}</td>
                  <td>{submission.formTitle || '-'}</td>
                  <td>{formatDate(submission.submittedAt)}</td>
                  <td>
                    <span className="pending-status-badge">
                      {submission.status?.replaceAll('_', ' ')}
                    </span>
                  </td>
                  <td>
                    <Link
                      to={`/office/submissions/review/${submission.submissionId}`}
                      className="pending-review-button"
                    >
                      Review
                    </Link>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>

      </div>
    </div>
  )
}

export default PendingSubmissions
