
import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './CorrectionForm.css'

function CorrectionForm() {
  const { submissionId } = useParams()
  const navigate = useNavigate()

  const [submission, setSubmission] = useState(null)
  const [correctionFields, setCorrectionFields] = useState([])
  const [answers, setAnswers] = useState({})
  const [files, setFiles] = useState({})
  const [loading, setLoading] = useState(false)
  const [pageLoading, setPageLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchCorrectionData() {
      try {
        const token = localStorage.getItem('token')
        const headers = {
          Authorization: `Bearer ${token}`
        }

        const submissionsResponse = await fetch(
          `${API_BASE_URL}/api/submissions/student`,
          { headers }
        )

        if (!submissionsResponse.ok) {
          throw new Error('Unable to load your submission')
        }

        const submissions = await submissionsResponse.json()

        const selectedSubmission = submissions.find(
          item => String(item.submissionId) === String(submissionId)
        )

        if (!selectedSubmission) {
          throw new Error('Submission not found')
        }

        if (selectedSubmission.status !== 'CORRECTION_REQUIRED') {
          throw new Error('This submission does not require correction')
        }

        setSubmission(selectedSubmission)

        // Fetch only the fields selected by the office.
        const correctionsResponse = await fetch(
          `${API_BASE_URL}/api/submissions/${submissionId}/corrections`,
          { headers }
        )

        if (!correctionsResponse.ok) {
          throw new Error('Unable to load the requested corrections')
        }

        const corrections = await correctionsResponse.json()

        if (!Array.isArray(corrections) || corrections.length === 0) {
          throw new Error('No fields have been selected for correction.')
        }

        const fieldsResponse = await fetch(
          `${API_BASE_URL}/api/forms/${selectedSubmission.formId}/fields`,
          { headers }
        )

        if (!fieldsResponse.ok) {
          throw new Error('Unable to load form field details')
        }

        const allFields = await fieldsResponse.json()

        // Keep only fields selected by the office.
        const requestedFields = corrections.map(correction => {
          const field = allFields.find(
            item => Number(item.id) === Number(correction.fieldId)
          )

          if (!field) {
            throw new Error(
              `Field details not found for field ID ${correction.fieldId}`
            )
          }

          return {
            ...field,
            correctionReason: correction.correctionReason
          }
        })

        setCorrectionFields(requestedFields)

        // Prefill only the requested fields with their previous answers.
        const initialAnswers = {}

        requestedFields.forEach(field => {
          const previousAnswer = selectedSubmission.answers?.find(
            answer => Number(answer.fieldId) === Number(field.id)
          )

          initialAnswers[field.id] = previousAnswer?.answerValue ?? ''
        })

        setAnswers(initialAnswers)

      } catch (err) {
        setError(err.message)
      } finally {
        setPageLoading(false)
      }
    }

    fetchCorrectionData()
  }, [submissionId])

  function handleAnswerChange(fieldId, value) {
    setAnswers(previous => ({
      ...previous,
      [fieldId]: value
    }))

    setError('')
  }

  function handleFileChange(fieldId, file) {
    if (!file) return

    const allowedTypes = [
      'application/pdf',
      'image/jpeg',
      'image/png'
    ]

    if (!allowedTypes.includes(file.type)) {
      setError('Only PDF, JPG and PNG files are allowed.')
      return
    }

    if (file.size > 5 * 1024 * 1024) {
      setError('File size must be less than 5 MB.')
      return
    }

    setFiles(previous => ({
      ...previous,
      [fieldId]: file
    }))

    handleAnswerChange(fieldId, file.name)
  }


async function handleSubmit(e) {
  e.preventDefault()
  setError('')

  // Validate every field requested by the office.
  const missingFields = correctionFields.filter(field => {
    if (field.fieldType?.toLowerCase() === 'file') {
      return !files[field.id]
    }

    return !String(answers[field.id] ?? '').trim()
  })

  if (missingFields.length > 0) {
    setError(
      `Please complete these requested fields: ${
        missingFields.map(field => field.label).join(', ')
      }`
    )
    return
  }

  if (!window.confirm('Are you sure you want to resubmit this application?')) {
    return
  }

  setLoading(true)

  try {
    const token = localStorage.getItem('token')

    // 1. Replace requested documents first, while the submission
    // is still in CORRECTION_REQUIRED status.
    for (const field of correctionFields) {
      const file = files[field.id]

      if (!file) continue

      const fileData = new FormData()
      fileData.append('file', file)

      const uploadResponse = await fetch(
        `${API_BASE_URL}/api/submissions/${submissionId}/files/${field.id}/replace`,
        {
          method: 'PUT',
          headers: {
            Authorization: `Bearer ${token}`
          },
          body: fileData
        }
      )

      if (!uploadResponse.ok) {
        const message = await uploadResponse.text()
        throw new Error(message || `Unable to replace ${field.label}`)
      }
    }

    // 2. Send only the requested correction answers.
    const submissionAnswers = correctionFields.map(field => ({
      fieldId: field.id,
      answerValue: answers[field.id]
    }))

    const response = await fetch(
      `${API_BASE_URL}/api/submissions/${submissionId}/resubmit`,
      {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify({
          formId: submission.formId,
          answers: submissionAnswers
        })
      }
    )

    if (!response.ok) {
      const message = await response.text()
      throw new Error(message || 'Unable to resubmit application')
    }

    alert('Application resubmitted successfully.')
    navigate('/student/submissions')

  } catch (err) {
    setError(err.message)
  } finally {
    setLoading(false)
  }
}

  function renderField(field) {
    const commonProps = {
      value: answers[field.id] ?? '',
      onChange: e => handleAnswerChange(field.id, e.target.value),
      required: true
    }

    switch (field.fieldType?.toLowerCase()) {
      case 'text':
        return <input type="text" {...commonProps} />

      case 'textarea':
        return <textarea rows="4" {...commonProps} />

      case 'number':
        return <input type="number" {...commonProps} />

      case 'date':
        return <input type="date" {...commonProps} />

      case 'dropdown':
        return (
          <select {...commonProps}>
            <option value="">Select an option</option>
            {(field.options || []).map((option, index) => (
              <option key={index} value={option}>
                {option}
              </option>
            ))}
          </select>
        )

      case 'file':
        return (
          <div>
            <p className="existing-file-name">
              Previously submitted: {answers[field.id] || 'No filename available'}
            </p>

            <input
              type="file"
              accept=".pdf,.jpg,.jpeg,.png"
              required
              onChange={e => handleFileChange(field.id, e.target.files[0])}
            />
            <small>Select the corrected file.</small>
          </div>
        )

      default:
        return <p>Unsupported field type: {field.fieldType}</p>
    }
  }

  if (pageLoading) {
    return (
      <div className="correction-page">
        Loading correction form...
      </div>
    )
  }

  if (!submission || error && correctionFields.length === 0) {
    return (
      <div className="correction-page">
        <p className="correction-error">{error}</p>
        <button onClick={() => navigate('/student/submissions')}>
          Back to My Submissions
        </button>
      </div>
    )
  }

  return (
    <div className="correction-page">
      <h1>Correct & Resubmit</h1>
      <p>Only the fields requiring correction are shown below.</p>

      <div className="correction-feedback">
        <strong>Office Feedback</strong>
        <p>{submission.officeFeedback || 'Please review the requested corrections below.'}</p>
      </div>

      <div className="correction-card">
        <h2>{submission.formTitle}</h2>

        {error && (
          <p className="correction-error">{error}</p>
        )}

        <form onSubmit={handleSubmit}>
          {correctionFields.map(field => (
            <div className="correction-form-group" key={field.id}>
              <label>
                {field.label} *
              </label>

              <div className="correction-field-reason">
                <strong>Reason for correction:</strong>
                <p>{field.correctionReason}</p>
              </div>

              {renderField(field)}
            </div>
          ))}

          <div className="correction-buttons">
            <button
              type="button"
              className="correction-cancel-button"
              onClick={() => navigate('/student/submissions')}
              disabled={loading}
            >
              Cancel
            </button>

            <button
              type="submit"
              className="correction-submit-button"
              disabled={loading}
            >
              {loading ? 'Resubmitting...' : 'Resubmit Application'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default CorrectionForm
