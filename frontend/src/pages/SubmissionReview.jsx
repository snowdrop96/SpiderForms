
import { useEffect, useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './SubmissionReview.css'

function SubmissionReview() {
  const { submissionId } = useParams()
  const navigate = useNavigate()

  const [submission, setSubmission] = useState(null)
  const [files, setFiles] = useState([])
  const [remarks, setRemarks] = useState('')
  const [corrections, setCorrections] = useState({})
  const [loading, setLoading] = useState(true)
  const [actionLoading, setActionLoading] = useState(false)
  const [error, setError] = useState('')

  // Only PENDING submissions can be reviewed.
  const canTakeAction = submission?.status === 'PENDING'

  useEffect(() => {
    async function fetchReviewData() {
      try {
        const token = localStorage.getItem('token')

        const headers = {
          Authorization: `Bearer ${token}`
        }

        const [submissionsResponse, filesResponse] = await Promise.all([
          fetch(`${API_BASE_URL}/api/submissions/office`, { headers }),
          fetch(`${API_BASE_URL}/api/submissions/${submissionId}/files`, {
            headers
          })
        ])

        if (!submissionsResponse.ok) {
          throw new Error('Unable to load submission information')
        }

        if (!filesResponse.ok) {
          throw new Error('Unable to load submitted documents')
        }

        const submissions = await submissionsResponse.json()
        const filesData = await filesResponse.json()

        const selectedSubmission = submissions.find(
          item => String(item.submissionId) === String(submissionId)
        )

        if (!selectedSubmission) {
          throw new Error('Submission not found or access denied')
        }

        setSubmission(selectedSubmission)
        setFiles(filesData)

      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    fetchReviewData()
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

  function toggleCorrection(fieldId, checked) {
    setCorrections(previous => {
      const updated = { ...previous }

      if (checked) {
        updated[fieldId] = {
          correctionReason: ''
        }
      } else {
        delete updated[fieldId]
      }

      return updated
    })

    setError('')
  }

  function updateCorrectionReason(fieldId, reason) {
    setCorrections(previous => ({
      ...previous,
      [fieldId]: {
        correctionReason: reason
      }
    }))

    setError('')
  }

  async function downloadFile(file) {
    try {
      const token = localStorage.getItem('token')

      const response = await fetch(
        `${API_BASE_URL}/api/submissions/files/${file.id}/download`,
        {
          headers: {
            Authorization: `Bearer ${token}`
          }
        }
      )

      if (!response.ok) {
        throw new Error('Unable to download document')
      }

      const blob = await response.blob()
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')

      link.href = url
      link.download = file.originalFileName
      document.body.appendChild(link)
      link.click()
      link.remove()

      window.URL.revokeObjectURL(url)

    } catch (err) {
      alert(err.message)
    }
  }

  async function handleReviewAction(status) {
    // Extra frontend protection.
    if (!canTakeAction) {
      setError('This submission is no longer available for review.')
      return
    }

    if (
      (status === 'CORRECTION_REQUIRED' || status === 'REJECTED') &&
      !remarks.trim()
    ) {
      setError(
        'Please enter feedback before requesting correction or rejecting.'
      )
      return
    }

    if (status === 'CORRECTION_REQUIRED') {
      const selectedCorrections = Object.entries(corrections)

      if (selectedCorrections.length === 0) {
        setError('Please select at least one field for correction.')
        return
      }

      if (
        selectedCorrections.some(
          ([, value]) => !value.correctionReason.trim()
        )
      ) {
        setError('Please provide a reason for every selected field.')
        return
      }
    }

    const actionLabel = {
      APPROVED: 'approve',
      CORRECTION_REQUIRED: 'request correction for',
      REJECTED: 'reject'
    }[status]

    if (
      !window.confirm(
        `Are you sure you want to ${actionLabel} this application?`
      )
    ) {
      return
    }

    try {
      setActionLoading(true)
      setError('')

      const token = localStorage.getItem('token')

      const response = await fetch(
        `${API_BASE_URL}/api/submissions/office/submissions/${submissionId}/action`,
        {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`
          },
          body: JSON.stringify({
            status,
            feedback: remarks.trim(),
            corrections: status === 'CORRECTION_REQUIRED'
              ? Object.entries(corrections).map(([fieldId, value]) => ({
                  fieldId: Number(fieldId),
                  correctionReason: value.correctionReason.trim()
                }))
              : []
          })
        }
      )

      if (!response.ok) {
        const message = await response.text()
        throw new Error(message || 'Unable to update submission')
      }

      alert('Submission updated successfully.')
      navigate('/office/submissions')

    } catch (err) {
      setError(err.message)
    } finally {
      setActionLoading(false)
    }
  }

  if (loading) {
    return (
      <div className="submission-review-page">
        Loading submission...
      </div>
    )
  }

  if (error && !submission) {
    return (
      <div className="submission-review-page">
        <p className="review-error">{error}</p>
        <Link to="/office/submissions">
          Back to Submissions
        </Link>
      </div>
    )
  }

  return (
    <div className="submission-review-page">

      <div className="review-navigation">
        <Link
          to="/office/submissions"
          className="review-back-link"
        >
          ← Back to Submissions
        </Link>

        <Link
          to={`/office/submissions/history/${submission.submissionId}`}
          className="review-history-link"
        >
          <span>View Application History</span>
          <span>→</span>
        </Link>
      </div>

      <h1>Review Submission</h1>
      <p>Review the student's application and submitted documents.</p>

      <div className="review-card">

        {/* Application Details */}
        <h2>Application Details</h2>

        <div className="review-details">
          <p>
            <strong>Student Name:</strong> {submission.studentName || '-'}
          </p>

          <p>
            <strong>Student Login ID:</strong> {submission.studentLoginId || '-'}
          </p>

          <p>
            <strong>Form Name:</strong> {submission.formTitle || '-'}
          </p>

          <p>
            <strong>Submission Date:</strong> {formatDate(submission.submittedAt)}
          </p>

          <p>
            <strong>Current Status:</strong>{' '}
            {submission.status?.replaceAll('_', ' ') || '-'}
          </p>
        </div>

        {/* Submitted Answers */}
        <div className="review-answers">
          <h2>Submitted Answers</h2>

          <p>
            {canTakeAction
              ? 'Select only the fields that the student needs to correct.'
              : 'Submitted answers are displayed in read-only mode.'}
          </p>

          {submission.answers?.length > 0 ? (
            submission.answers.map((answer, index) => (
              <div
                className="review-answer-item"
                key={answer.fieldId || index}
              >

                <div className="review-answer-content">
                  <strong>{answer.fieldLabel}</strong>
                  <p>{answer.answerValue || '-'}</p>
                </div>

                {canTakeAction && (
                  <>
                    <label className="correction-select-label">
                      <input
                        type="checkbox"
                        checked={Boolean(corrections[answer.fieldId])}
                        onChange={e =>
                          toggleCorrection(answer.fieldId, e.target.checked)
                        }
                      />
                      Request correction
                    </label>

                    {corrections[answer.fieldId] && (
                      <div className="field-correction-reason">
                        <label>
                          Correction reason for {answer.fieldLabel}
                        </label>

                        <textarea
                          value={corrections[answer.fieldId].correctionReason}
                          onChange={e =>
                            updateCorrectionReason(
                              answer.fieldId,
                              e.target.value
                            )
                          }
                          placeholder="Explain what needs to be corrected..."
                          rows="3"
                          maxLength={2000}
                        />
                      </div>
                    )}
                  </>
                )}

              </div>
            ))
          ) : (
            <p>No submitted answers available.</p>
          )}
        </div>

        {/* Submitted Documents */}
        <div className="review-documents">
          <h2>Submitted Documents</h2>

          {files.length > 0 ? (
            files.map(file => (
              <div className="review-document-item" key={file.id}>
                <div>
                  <strong>{file.originalFileName}</strong>
                  <p>{file.contentType || 'Unknown file type'}</p>
                  <span>{formatDate(file.uploadedAt)}</span>
                </div>

                <button
                  type="button"
                  className="document-download-button"
                  onClick={() => downloadFile(file)}
                >
                  Download
                </button>
              </div>
            ))
          ) : (
            <p>No documents uploaded.</p>
          )}
        </div>

        {/* Read-only notice */}
        {!canTakeAction && (
          <div className="read-only-notice">
            <strong>View Only</strong>
            <p>
              This application is currently{' '}
              {submission.status?.replaceAll('_', ' ').toLowerCase()}.
              Review actions are not available.
            </p>
          </div>
        )}

        {/* Review Actions - Only for PENDING submissions */}
        {canTakeAction && (
          <div className="review-actions">
            <h2>Review Action</h2>

            {error && (
              <p className="review-error">{error}</p>
            )}

            <div className="review-remarks">
              <label htmlFor="remarks">
                General Remarks / Feedback
              </label>

              <textarea
                id="remarks"
                value={remarks}
                onChange={e => {
                  setRemarks(e.target.value)
                  setError('')
                }}
                maxLength={2000}
                placeholder="Enter general feedback for the student..."
                rows="4"
              />
            </div>

            <div className="review-action-buttons">

              <button
                className="approve-button"
                disabled={actionLoading}
                onClick={() => handleReviewAction('APPROVED')}
              >
                {actionLoading ? 'Processing...' : 'Approve'}
              </button>

              <button
                className="correction-button"
                disabled={actionLoading}
                onClick={() => handleReviewAction('CORRECTION_REQUIRED')}
              >
                {actionLoading ? 'Processing...' : 'Request Correction'}
              </button>

              <button
                className="reject-button"
                disabled={actionLoading}
                onClick={() => handleReviewAction('REJECTED')}
              >
                {actionLoading ? 'Processing...' : 'Reject'}
              </button>

            </div>
          </div>
        )}

      </div>
    </div>
  )
}

export default SubmissionReview
