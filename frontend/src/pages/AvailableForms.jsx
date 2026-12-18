
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import API_BASE_URL from '../services/api'

import './StudentDashboard.css'
import './AvailableForms.css'

function AvailableForms() {
  const [forms, setForms] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchForms() {
      try {
        const token = localStorage.getItem('token')

        const response = await fetch(
          `${API_BASE_URL}/api/forms/available`,
          {
            method: 'GET',
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )

        if (!response.ok) {
          throw new Error('Unable to load available forms')
        }

        const data = await response.json()
        setForms(data)

      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    fetchForms()
  }, [])

  return (
    <div className="dashboard-main">

      <h1>Available Forms</h1>

      <p>View forms available for your department.</p>

      {loading && <p>Loading available forms...</p>}

      {error && <p className="error-message">{error}</p>}

      {!loading && !error && forms.length === 0 && (
        <p>No forms are currently available for you.</p>
      )}

      {!loading && !error && forms.length > 0 && (
        <div className="dashboard-cards">

          {forms.map((form) => (
            <div className="dashboard-card" key={form.id}>

              <h3>{form.title}</h3>

              <p>{form.description}</p>

              <Link
                to={`/student/forms/details?id=${form.id}`}
                className="view-details-link"
              >
                View Details
              </Link>

            </div>
          ))}

        </div>
      )}

    </div>
  )
}

export default AvailableForms
