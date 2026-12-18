
import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './SubmissionDetails.css'

function SubmissionDetails() {
  const { submissionId } = useParams()

  const [submission, setSubmission] = useState(null)
  const [files, setFiles] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [downloadingFileId, setDownloadingFileId] = useState(null)

  useEffect(() => {
    async function fetchDetails() {
      try {
        const token = localStorage.getItem('token')
        const headers = {
          Authorization: `Bearer ${token}`
        }

        const [submissionResponse, filesResponse] = await Promise.all([
          fetch(`${API_BASE_URL}/api/submissions/student`, { headers }),
          fetch(`${API_BASE_URL}/api/submissions/${submissionId}/files`, { headers })
        ])

        if (!submissionResponse.ok) {
          throw new Error('Unable to load submission details')
        }

        if (!filesResponse.ok) {
          throw new Error('Unable to load uploaded documents')
        }

        const submissions = await submissionResponse.json()
        const filesData = await filesResponse.json()

        const selectedSubmission = submissions.find(
          item => String(item.submissionId) === String(submissionId)
        )

        if (!selectedSubmission) {
          throw new Error('Submission not found')
        }

        setSubmission(selectedSubmission)
        setFiles(filesData)

      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    fetchDetails()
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

  async function downloadFile(file) {
    try {
      setDownloadingFileId(file.id)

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
        throw new Error('Unable to download this document')
      }

      const blob = await response.blob()
      const downloadUrl = window.URL.createObjectURL(blob)
      const link = document.createElement('a')

      link.href = downloadUrl
      link.download = file.originalFileName
      document.body.appendChild(link)
      link.click()
      link.remove()

      window.URL.revokeObjectURL(downloadUrl)

    } catch (err) {
      alert(err.message)
    } finally {
      setDownloadingFileId(null)
    }
  }

  if (loading) {
    return <div className="submission-details-page">Loading submission details...</div>
  }

  if (error) {
    return (
      <div className="submission-details-page">
        <p className="details-error">{error}</p>
        <Link to="/student/submissions">Back to My Submissions</Link>
      </div>
    )
  }

  return (
    <div className="submission-details-page">

      <Link to="/student/submissions" className="details-back-link">
        ← Back to My Submissions
      </Link>

      <div className="details-heading">
        <div>
          <h1>Submission Details</h1>
          <p>View your submitted application and uploaded documents.</p>
        </div>

        <span className={`details-status ${getStatusClass(submission.status)}`}>
          {submission.status?.replaceAll('_', ' ')}
        </span>
      </div>

      <section className="details-card">
        <h2>Application Information</h2>

        <div className="details-info-grid">
          <div>
            <span className="details-label">Form Name</span>
            <p>{submission.formTitle || '-'}</p>
          </div>


          <div>
            <span className="details-label">Submitted On</span>
            <p>{formatDate(submission.submittedAt)}</p>
          </div>

          <div>
            <span className="details-label">Current Status</span>
            <p>{submission.status?.replaceAll('_', ' ') || '-'}</p>
          </div>
        </div>

        {submission.officeFeedback && (
          <div className="details-feedback">
            <h3>Office Feedback</h3>
            <p>{submission.officeFeedback}</p>
          </div>
        )}
      </section>

      <section className="details-card">
        <h2>Submitted Answers</h2>

        {submission.answers?.length > 0 ? (
          <div className="answers-list">
            {submission.answers.map((answer, index) => (
              <div className="answer-item" key={index}>
                <span className="details-label">{answer.fieldLabel}</span>
                <p>{answer.answerValue || '-'}</p>
              </div>
            ))}
          </div>
        ) : (
          <p className="details-empty">No answer details available.</p>
        )}
      </section>

      <section className="details-card">
        <h2>Uploaded Documents</h2>

        {files.length > 0 ? (
          <div className="documents-list">
            {files.map(file => (
              <div className="document-item" key={file.id}>
                <div className="document-info">
                  <h3>{file.originalFileName}</h3>
                  <p>{file.contentType || 'Unknown file type'}</p>
                  <span>{formatDate(file.uploadedAt)}</span>
                </div>

                <button
                  type="button"
                  onClick={() => downloadFile(file)}
                  disabled={downloadingFileId === file.id}
                  className="document-download-button"
                >
                  {downloadingFileId === file.id ? 'Downloading...' : 'Download'}
                </button>
              </div>
            ))}
          </div>
        ) : (
          <p className="details-empty">No documents uploaded.</p>
        )}
      </section>

      <Link
        to={`/student/submissions/history/${submissionId}`}
        className="details-history-link"
      >
        View Approval History →
      </Link>

    </div>
  )
}

export default SubmissionDetails
