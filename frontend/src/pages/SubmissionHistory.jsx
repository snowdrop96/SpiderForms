
import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './SubmissionHistory.css'

function SubmissionHistory() {
  const { submissionId } = useParams()

  const [submission, setSubmission] = useState(null)
  const [history, setHistory] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchHistoryData() {
      try {
        const token = localStorage.getItem('token')

        const headers = {
          Authorization: `Bearer ${token}`
        }

        const [submissionResponse, historyResponse] = await Promise.all([
          fetch(`${API_BASE_URL}/api/submissions/student`, { headers }),
          fetch(`${API_BASE_URL}/api/submissions/${submissionId}/history`, {
            headers
          })
        ])

        if (!submissionResponse.ok) {
          throw new Error('Unable to load submission details')
        }

        if (!historyResponse.ok) {
          throw new Error('Unable to load submission history')
        }

        const submissions = await submissionResponse.json()
        const historyData = await historyResponse.json()

        const selectedSubmission = submissions.find(
          item => String(item.submissionId) === String(submissionId)
        )

        if (!selectedSubmission) {
          throw new Error('Submission not found')
        }

        setSubmission(selectedSubmission)
        setHistory(historyData)

      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    fetchHistoryData()
  }, [submissionId])

  function formatDate(date) {
    if (!date) return '-'

    return new Date(date).toLocaleString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  function getStatusClass(status) {
    return status?.toLowerCase()
      .replaceAll('_', '-')
      .replaceAll(' ', '-') || ''
  }

  function getStatusLabel(status) {
    const labels = {
      PENDING: 'Pending',
      APPROVED: 'Approved',
      COMPLETED: 'Approved',
      REJECTED: 'Rejected',
      CORRECTION_REQUIRED: 'Correction Required'
    }

    return labels[status?.toUpperCase()] ||
      status?.replaceAll('_', ' ') ||
      'Not available'
  }

  function getActionLabel(action) {
    const labels = {
      SUBMITTED: 'Application Submitted',
      CORRECTION_REQUIRED: 'Correction Required',
      RESUBMITTED: 'Application Resubmitted',
      APPROVED: 'Approved',
      REJECTED: 'Rejected'
    }

    return labels[action?.toUpperCase()] ||
      action?.replaceAll('_', ' ') ||
      'Application Updated'
  }

  function getActionStatusLabel(action) {
    const labels = {
      SUBMITTED: 'Submitted',
      CORRECTION_REQUIRED: 'Correction Required',
      RESUBMITTED: 'Resubmitted',
      APPROVED: 'Approved',
      REJECTED: 'Rejected'
    }

    return labels[action?.toUpperCase()] ||
      action?.replaceAll('_', ' ') ||
      'Updated'
  }

  if (loading) {
    return (
      <div className="history-page">
        <p>Loading submission history...</p>
      </div>
    )
  }

  if (error) {
    return (
      <div className="history-page">
        <Link to="/student/submissions" className="back-link">
          ← Back to My Submissions
        </Link>
        <p className="error-message">{error}</p>
      </div>
    )
  }

  return (
    <div className="history-page">

      <Link to="/student/submissions" className="back-link">
        ← Back to My Submissions
      </Link>

      <h1>Submission History</h1>

      <div className="history-card">

        <div className="history-overview">
          <div>
            <p className="overview-label">OVERALL APPLICATION STATUS</p>
            <h2>{submission.formTitle}</h2>
            <p className="timeline-date">
              Submission ID: {submission.submissionId}
            </p>
          </div>

          <span className={`history-status ${getStatusClass(submission.status)}`}>
            {getStatusLabel(submission.status)}
          </span>
        </div>

        <h2 className="journey-heading">Approval Journey</h2>

        {history.length === 0 ? (
          <p className="no-history">
            No approval history available for this submission.
          </p>
        ) : (
          history.map((item, index) => (
            <div className="timeline-item" key={index}>

              <div
                className={`timeline-dot ${getStatusClass(item.action)}`}
              />

              <div className="timeline-content">

                <h3>{item.officeName || 'Application Submission'}</h3>

                <h4>{getActionLabel(item.action)}</h4>

                <p className="timeline-date">
                  {formatDate(item.changedAt)}
                </p>

                {item.action && (
                  <p>
                    Decision:{' '}
                    <span className={`history-status ${getStatusClass(item.action)}`}>
                      {getActionStatusLabel(item.action)}
                    </span>
                  </p>
                )}

                {item.feedback && (
                  <p className="timeline-feedback">
                    {item.feedback}
                  </p>
                )}

              </div>
            </div>
          ))
        )}

      </div>
    </div>
  )
}

export default SubmissionHistory
