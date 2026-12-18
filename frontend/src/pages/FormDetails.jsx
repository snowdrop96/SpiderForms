
import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './FormDetails.css'

function FormDetails() {
  const [searchParams] = useSearchParams()
  const formId = searchParams.get('id')

  const [form, setForm] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchFormDetails() {
      try {
        const token = localStorage.getItem('token')

        const response = await fetch(
          `${API_BASE_URL}/api/forms/available`,
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )

        if (!response.ok) {
          throw new Error('Unable to load form details')
        }

        const forms = await response.json()

        const selectedForm = forms.find(
          item => String(item.id) === String(formId)
        )

        if (!selectedForm) {
          throw new Error('Form not found or unavailable')
        }

        setForm(selectedForm)

      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    if (formId) {
      fetchFormDetails()
    } else {
      setError('No form selected')
      setLoading(false)
    }
  }, [formId])

  if (loading) {
    return <div className="form-details-page">Loading form details...</div>
  }

  if (error) {
    return <div className="form-details-page">{error}</div>
  }

  return (
    <div className="form-details-page">

      <h1>{form.title}</h1>

      <p className="form-description">
        {form.description}
      </p>

      <div className="form-details-card">

        <h2>Form Information</h2>

        <p>{form.description}</p>

        <Link
          to={`/student/forms/apply?id=${form.id}`}
          className="apply-button"
        >
          Apply Now
        </Link>

      </div>

    </div>
  )
}

export default FormDetails
