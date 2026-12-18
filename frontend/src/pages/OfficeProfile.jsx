
import { useEffect, useState } from 'react'
import API_BASE_URL from '../services/api'
import './OfficeProfile.css'

function OfficeProfile() {
  const [profile, setProfile] = useState(null)
  const [name, setName] = useState('')

  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [isEditing, setIsEditing] = useState(false)

  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [passwordMessage, setPasswordMessage] = useState('')
  const [passwordError, setPasswordError] = useState('')
  const [changingPassword, setChangingPassword] = useState(false)

  const token = localStorage.getItem('token')

  // Fetch office profile
  useEffect(() => {
    async function fetchProfile() {
      try {
        const response = await fetch(
          `${API_BASE_URL}/api/office/profile`,
          {
            method: 'GET',
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )

        if (!response.ok) {
          throw new Error('Failed to fetch office profile')
        }

        const data = await response.json()

        setProfile(data)
        setName(data.name || '')

      } catch (error) {
        setError(error.message)
      } finally {
        setLoading(false)
      }
    }

    fetchProfile()
  }, [])

  // Update office profile
  async function handleUpdateProfile(e) {
    e.preventDefault()

    setSaving(true)
    setError('')
    setMessage('')

    try {
      const response = await fetch(
        `${API_BASE_URL}/api/office/profile`,
        {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`
          },
          body: JSON.stringify({ name })
        }
      )

      if (!response.ok) {
        throw new Error(
          await response.text() || 'Failed to update profile'
        )
      }

      const updatedProfile = await response.json()

      setProfile(updatedProfile)
      setName(updatedProfile.name)
      setIsEditing(false)
      setMessage('Profile updated successfully.')

      // Synchronize updated name with localStorage
      const storedUser = JSON.parse(
        localStorage.getItem('user') || '{}'
      )

      localStorage.setItem(
        'user',
        JSON.stringify({
          ...storedUser,
          name: updatedProfile.name
        })
      )

    } catch (error) {
      setError(error.message)
    } finally {
      setSaving(false)
    }
  }

  // Change office password
  async function handleChangePassword(e) {
    e.preventDefault()

    setPasswordMessage('')
    setPasswordError('')

    if (newPassword !== confirmPassword) {
      setPasswordError(
        'New password and confirmation do not match.'
      )
      return
    }

    if (newPassword.trim().length === 0) {
      setPasswordError('New password cannot be empty.')
      return
    }

    setChangingPassword(true)

    try {
      const response = await fetch(
        `${API_BASE_URL}/api/office/profile/password`,
        {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`
          },
          body: JSON.stringify({
            currentPassword,
            newPassword
          })
        }
      )

      if (!response.ok) {
        throw new Error(
          await response.text() || 'Failed to change password.'
        )
      }

      const data = await response.json()

      setPasswordMessage(
        data.message || 'Password changed successfully.'
      )

      setCurrentPassword('')
      setNewPassword('')
      setConfirmPassword('')

    } catch (error) {
      setPasswordError(error.message)
    } finally {
      setChangingPassword(false)
    }
  }

  if (loading) {
    return <p>Loading office profile...</p>
  }

  if (error && !profile) {
    return <p>{error}</p>
  }

  if (!profile) {
    return <p>Profile not found.</p>
  }

  return (
    <div className="office-profile-page">

      <h1>Office Profile</h1>
      <p>Manage your office account information.</p>

      {message && <p>{message}</p>}
      {error && <p>{error}</p>}

      {/* Profile Details */}
      <div className="office-profile-card">

        <div>
          <strong>Office Name</strong>

          {isEditing ? (
            <form onSubmit={handleUpdateProfile}>

              <input
                type="text"
                value={name}
                onChange={(e) => setName(e.target.value)}
                maxLength={100}
                required
              />

              <button type="submit" disabled={saving}>
                {saving ? 'Saving...' : 'Save Changes'}
              </button>

              <button
                type="button"
                onClick={() => {
                  setName(profile.name)
                  setIsEditing(false)
                  setError('')
                }}
              >
                Cancel
              </button>

            </form>
          ) : (
            <>
              <p>{profile.name}</p>

              <button
                type="button"
                onClick={() => setIsEditing(true)}
              >
                Edit Profile
              </button>
            </>
          )}
        </div>

        <div>
          <strong>Login ID</strong>
          <p>{profile.loginId}</p>
        </div>

        <div>
          <strong>Account Role</strong>
          <p>{profile.role || 'OFFICE'}</p>
        </div>

      </div>

      {/* Change Password */}
      <div className="office-password-card">

        <h2>Change Password</h2>
        <p>Update your office account password securely.</p>

        {passwordMessage && (
          <p>{passwordMessage}</p>
        )}

        {passwordError && (
          <p>{passwordError}</p>
        )}

        <form onSubmit={handleChangePassword}>

          <div>
            <label>Current Password</label>
            <input
              type="password"
              value={currentPassword}
              onChange={(e) => setCurrentPassword(e.target.value)}
              required
            />
          </div>

          <div>
            <label>New Password</label>
            <input
              type="password"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              required
            />
          </div>

          <div>
            <label>Confirm New Password</label>
            <input
              type="password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              required
            />
          </div>

          <button
            type="submit"
            disabled={changingPassword}
          >
            {changingPassword
              ? 'Changing Password...'
              : 'Change Password'}
          </button>

        </form>

      </div>

    </div>
  )
}

export default OfficeProfile
