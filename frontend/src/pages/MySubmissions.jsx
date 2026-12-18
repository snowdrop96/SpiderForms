
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './MySubmissions.css'

function MySubmissions() {
  const [submissions, setSubmissions] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchSubmissions() {
      try {
        const token = localStorage.getItem('token')

        const response = await fetch(
          `${API_BASE_URL}/api/submissions/student`,
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )

        if (!response.ok) {
          throw new Error('Unable to load your submissions')
        }

        const data = await response.json()
        setSubmissions(data)

      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    fetchSubmissions()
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
      case 'PENDING': return 'pending'
      case 'APPROVED':
      case 'COMPLETED': return 'approved'
      case 'REJECTED': return 'rejected'
      case 'CORRECTION_REQUIRED':
      case 'REQUEST_CORRECTION': return 'correction'
      default: return ''
    }
  }

  if (loading) {
    return <div className="dashboard-main">Loading submissions...</div>
  }

  if (error) {
    return <div className="dashboard-main">{error}</div>
  }

  return (
    <div className="dashboard-main">
      <h1>My Submissions</h1>
      <p>Track the status of your submitted forms.</p>

      {submissions.length === 0 ? (
        <p>You haven't submitted any forms yet.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Form Name</th>
              <th>Submitted On</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>

          <tbody>
            {submissions.map(submission => (
              <tr key={submission.submissionId}>
                <td>{submission.formTitle}</td>

                <td>{formatDate(submission.submittedAt)}</td>

                <td>
                  <span className={`status-badge ${getStatusClass(submission.status)}`}>
                    {submission.status?.replaceAll('_', ' ')}
                  </span>
                </td>

                <td>
                  <div className="submission-actions">

                    <Link
                      to={`/student/submissions/details/${submission.submissionId}`}
                      className="details-link"
                    >
                      View Details
                    </Link>

                    <Link
                      to={`/student/submissions/history/${submission.submissionId}`}
                      className="history-link"
                    >
                      View History
                    </Link>

                    {submission.status?.toUpperCase() === 'CORRECTION_REQUIRED' && (
                      <Link
                        to={`/student/submissions/correct/${submission.submissionId}`}
                        className="correction-link"
                      >
                        Correct & Resubmit
                      </Link>
                    )}

                  </div>

                  {submission.status?.toUpperCase() === 'CORRECTION_REQUIRED' &&
                    submission.officeFeedback && (
                      <div className="office-feedback">
                        <strong>Office Feedback:</strong>
                        <p>{submission.officeFeedback}</p>
                      </div>
                    )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

export default MySubmissions
