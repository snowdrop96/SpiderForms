
import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './ApplicationForm.css'

function ApplicationForm() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const formId = searchParams.get('id')

  const [form, setForm] = useState(null)
  const [fields, setFields] = useState([])
  const [answers, setAnswers] = useState({})
  const [files, setFiles] = useState({})
  const [loading, setLoading] = useState(false)
  const [pageLoading, setPageLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchApplicationData() {
      try {
        const token = localStorage.getItem('token')

        const formResponse = await fetch(
          `${API_BASE_URL}/api/forms/available`,
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )

        if (!formResponse.ok) {
          throw new Error('Unable to load application form')
        }

        const forms = await formResponse.json()

        const selectedForm = forms.find(
          item => String(item.id) === String(formId)
        )

        if (!selectedForm) {
          throw new Error('Selected form was not found')
        }

        setForm(selectedForm)

        const fieldsResponse = await fetch(
          `${API_BASE_URL}/api/forms/${formId}/fields`,
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )

        if (!fieldsResponse.ok) {
          throw new Error('Unable to load form fields')
        }

        const formFields = await fieldsResponse.json()

        setFields(formFields)

        const initialAnswers = {}
        formFields.forEach(field => {
          initialAnswers[field.id] = ''
        })

        setAnswers(initialAnswers)

      } catch (err) {
        setError(err.message)
      } finally {
        setPageLoading(false)
      }
    }

    if (formId) {
      fetchApplicationData()
    } else {
      setError('No form selected')
      setPageLoading(false)
    }
  }, [formId])

  function handleAnswerChange(fieldId, value) {
    setAnswers(previous => ({
      ...previous,
      [fieldId]: value
    }))
  }

  function handleFileChange(fieldId, file) {
    if (!file) return

    const allowedTypes = [
      'application/pdf',
      'image/jpeg',
      'image/png'
    ]

    if (!allowedTypes.includes(file.type)) {
      alert('Only PDF, JPG and PNG files are allowed.')
      return
    }

    if (file.size > 5 * 1024 * 1024) {
      alert('File size must be less than 5 MB.')
      return
    }

    setFiles(previous => ({
      ...previous,
      [fieldId]: file
    }))

    // The filename is sent as the answer value.
    // The actual file is uploaded separately after submission.
    handleAnswerChange(fieldId, file.name)
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setLoading(true)
    setError('')

    try {
      const token = localStorage.getItem('token')

      const submissionAnswers = fields.map(field => ({
        fieldId: field.id,
        answerValue: answers[field.id] ?? ''
      }))

      const response = await fetch(
        `${API_BASE_URL}/api/submissions`,
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`
          },
          body: JSON.stringify({
            formId: Number(formId),
            answers: submissionAnswers
          })
        }
      )

      if (!response.ok) {
        const message = await response.text()
        throw new Error(message || 'Unable to submit application')
      }

      const submissionId = await response.json()

      // Upload selected files after the submission is created.
      for (const file of Object.values(files)) {
        const fileData = new FormData()
        fileData.append('file', file)

        const uploadResponse = await fetch(
          `${API_BASE_URL}/api/submissions/${submissionId}/files`,
          {
            method: 'POST',
            headers: {
              Authorization: `Bearer ${token}`
            },
            body: fileData
          }
        )

        if (!uploadResponse.ok) {
          throw new Error(
            'Application was submitted, but a file upload failed.'
          )
        }
      }

      navigate('/student/forms/submission-success')

    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  function renderField(field) {
    const commonProps = {
      required: field.required,
      value: answers[field.id] ?? '',
      onChange: e => handleAnswerChange(field.id, e.target.value)
    }

    switch (field.fieldType?.toLowerCase()) {
      case 'text':
        return (
          <input
            type="text"
            {...commonProps}
          />
        )

      case 'textarea':
        return (
          <textarea
            rows="4"
            {...commonProps}
          />
        )

      case 'number':
        return (
          <input
            type="number"
            {...commonProps}
          />
        )

      case 'date':
        return (
          <input
            type="date"
            {...commonProps}
          />
        )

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
          <input
            type="file"
            accept=".pdf,.jpg,.jpeg,.png"
            required={field.required}
            onChange={e =>
              handleFileChange(field.id, e.target.files[0])
            }
          />
        )

      default:
        return <p>Unsupported field type: {field.fieldType}</p>
    }
  }

  if (pageLoading) {
    return (
      <div className="application-page">
        <p>Loading application form...</p>
      </div>
    )
  }

  if (error && !form) {
    return (
      <div className="application-page">
        <p className="error-message">{error}</p>
      </div>
    )
  }

  return (
    <div className="application-page">
      <h1>{form.title} Application</h1>

      <p className="application-description">
        {form.description}
      </p>

      <div className="application-card">
        <h2>Application Details</h2>

        {error && (
          <p className="error-message">{error}</p>
        )}

        <form onSubmit={handleSubmit}>
          {fields.map(field => (
            <div className="form-group" key={field.id}>
              <label>
                {field.label}
                {field.required && ' *'}
              </label>

              {renderField(field)}
            </div>
          ))}

          <button
            type="submit"
            className="submit-application"
            disabled={loading}
          >
            {loading && <span className="loading-spinner"></span>}
            {loading ? 'Submitting...' : 'Submit Application'}
          </button>
        </form>
      </div>
    </div>
  )
}

export default ApplicationForm
