
import { useState, useEffect } from 'react'
import API_BASE_URL from '../services/api'
import './ManageOffices.css'

function ManageOffices() {
  const [offices, setOffices] = useState([])
  const [showForm, setShowForm] = useState(false)

  const [officeName, setOfficeName] = useState('')
  const [loginId, setLoginId] = useState('')
  const [password, setPassword] = useState('')

  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [deletingId, setDeletingId] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const token = localStorage.getItem('token')

  // Load offices from the database
  async function fetchOffices() {
    setLoading(true)
    setError('')

    try {
      const response = await fetch(`${API_BASE_URL}/api/admin/offices`, {
        headers: {
          Authorization: `Bearer ${token}`
        }
      })

      if (!response.ok) {
        const message = await response.text()
        throw new Error(message || 'Unable to load offices')
      }

      const data = await response.json()
      setOffices(data)

    } catch (err) {
      setError(err.message || 'Unable to load offices')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchOffices()
  }, [])

  // Create office account
  async function handleAddOffice(event) {
    event.preventDefault()

    setError('')
    setSuccess('')

    if (!officeName.trim() || !loginId.trim() || !password) {
      setError('Please fill in all required fields.')
      return
    }

    if (password.length < 8) {
      setError('Password must contain at least 8 characters.')
      return
    }

    setSaving(true)

    try {
      const response = await fetch(`${API_BASE_URL}/api/admin/offices`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify({
          name: officeName.trim(),
          loginId: loginId.trim(),
          password: password
        })
      })

      const message = await response.text()

      if (!response.ok) {
        throw new Error(message || 'Unable to create office account')
      }

      setOfficeName('')
      setLoginId('')
      setPassword('')
      setShowForm(false)

      setSuccess(message || 'Office account created successfully.')

      await fetchOffices()

    } catch (err) {
      setError(err.message || 'Unable to create office account')
    } finally {
      setSaving(false)
    }
  }

  // Delete office account
  async function handleRemoveOffice(office) {
    const confirmed = window.confirm(
      `Are you sure you want to delete the office account "${office.name}"?`
    )

    if (!confirmed) return

    setError('')
    setSuccess('')
    setDeletingId(office.loginId)

    try {
      const response = await fetch(
        `${API_BASE_URL}/api/admin/offices/${encodeURIComponent(office.loginId)}`,
        {
          method: 'DELETE',
          headers: {
            Authorization: `Bearer ${token}`
          }
        }
      )

      const message = await response.text()

      if (!response.ok) {
        throw new Error(message || 'Unable to delete office account')
      }

      setSuccess(message || 'Office account deleted successfully.')

      await fetchOffices()

    } catch (err) {
      setError(err.message || 'Unable to delete office account')
    } finally {
      setDeletingId(null)
    }
  }

  return (
    <div className="manage-offices-page">

      <div className="manage-offices-header">
        <div>
          <h1>Manage Offices</h1>
          <p>Create and manage office accounts registered in SpiderForms.</p>
        </div>

        <button
          type="button"
          onClick={() => {
            setShowForm(!showForm)
            setError('')
            setSuccess('')
          }}
          className="add-office-button"
        >
          {showForm ? 'Cancel' : '+ Add Office'}
        </button>
      </div>

      {error && (
        <div className="office-alert office-alert-error">
          {error}
        </div>
      )}

      {success && (
        <div className="office-alert office-alert-success">
          {success}
        </div>
      )}

      {showForm && (
        <div className="manage-office-form">

          <h2>Create Office Account</h2>

          <form onSubmit={handleAddOffice}>

            <div className="office-form-group">
              <label htmlFor="officeName">Office Name *</label>
              <input
                id="officeName"
                type="text"
                placeholder="Enter office name"
                value={officeName}
                onChange={(e) => setOfficeName(e.target.value)}
                maxLength="100"
                required
              />
            </div>

            <div className="office-form-group">
              <label htmlFor="officeLoginId">Login ID *</label>
              <input
                id="officeLoginId"
                type="text"
                placeholder="Enter office login ID"
                value={loginId}
                onChange={(e) => setLoginId(e.target.value)}
                required
              />
            </div>

            <div className="office-form-group">
              <label htmlFor="officePassword">Password *</label>
              <input
                id="officePassword"
                type="password"
                placeholder="Minimum 8 characters"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                minLength="8"
                maxLength="72"
                required
              />
            </div>

            <button
              type="submit"
              className="save-office-button"
              disabled={saving}
            >
              {saving ? 'Creating Account...' : 'Create Office Account'}
            </button>

          </form>
        </div>
      )}

      <div className="manage-offices-table-card">

        <div className="manage-offices-table-header">
          <h2>Registered Offices</h2>
          <span>{offices.length} Offices</span>
        </div>

        {loading ? (
          <p className="office-loading">Loading offices...</p>
        ) : (
          <div className="manage-offices-table-wrapper">

            <table className="manage-offices-table">

              <thead>
                <tr>
                  <th>Office Name</th>
                  <th>Login ID</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {offices.map(office => (
                  <tr key={office.id}>
                    <td>{office.name}</td>
                    <td>{office.loginId}</td>
                    <td>
                      <button
                        type="button"
                        className="remove-office-button"
                        onClick={() => handleRemoveOffice(office)}
                        disabled={deletingId === office.loginId}
                      >
                        {deletingId === office.loginId
                          ? 'Deleting...'
                          : 'Remove'}
                      </button>
                    </td>
                  </tr>
                ))}

                {offices.length === 0 && (
                  <tr>
                    <td colSpan="3" className="manage-offices-empty">
                      No offices available.
                    </td>
                  </tr>
                )}

              </tbody>
            </table>

          </div>
        )}

      </div>

    </div>
  )
}

export default ManageOffices
