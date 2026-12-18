
import { useEffect, useState } from 'react'
import API_BASE_URL from '../services/api'
import './ManageForms.css'
import { Link } from 'react-router-dom'

function ManageForms() {
  const [forms, setForms] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchForms() {
      try {
        const token = localStorage.getItem('token')

        const response = await fetch(`${API_BASE_URL}/api/forms/mine`, {
          method: 'GET',
          headers: {
            Authorization: `Bearer ${token}`
          }
        })

        if (!response.ok) {
          throw new Error(await response.text() || 'Failed to fetch forms')
        }

        const data = await response.json()
        setForms(data)
      } catch (error) {
        console.error('Error fetching forms:', error)
        setError(error.message || 'Could not load forms.')
      } finally {
        setLoading(false)
      }
    }

    fetchForms()
  }, [])

  return (
    <div className="manage-forms-page">
      <h1>Manage Forms</h1>
      <p>View and manage forms created by your office.</p>

      <div className="manage-forms-table">
        <table>
          <thead>
              <tr>
                  <th>Form ID</th>
                  <th>Form Name</th>
                  <th>Description</th>
                  <th>Action</th>
              </tr>
          </thead>

          <tbody>
            {loading ? (
              <tr>
                <td colSpan="4">Loading forms...</td>
              </tr>
            ) : error ? (
              <tr>
                <td colSpan="4">{error}</td>
              </tr>
            ) : forms.length === 0 ? (
              <tr>
                <td colSpan="4" className="empty-forms">
                  No forms created yet.
                </td>
              </tr>
            ) : (
              forms.map(form => (
                <tr key={form.id}>
                    <td>{form.id}</td>
                    <td>{form.title}</td>
                    <td>{form.description || '—'}</td>
                    <td>
                        <Link
                            to={`/office/forms/${form.id}/submissions`}
                            className="view-submissions-button"
                        >
                            View Submissions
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

export default ManageForms
