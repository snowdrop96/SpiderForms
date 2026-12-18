
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './StudentRegistration.css'

function StudentRegistration() {
  const navigate = useNavigate()

  const [formData, setFormData] = useState({
    name: '',
    rollNumber: '',
    password: '',
    confirmPassword: '',
    department: '',
    year: '',
    course: ''
  })

  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)
  const [showPassword, setShowPassword] = useState(false)

  function handleChange(event) {
    const { name, value } = event.target

    setFormData(prev => ({
      ...prev,
      [name]: value
    }))

    setError('')
    setSuccess('')
  }

  async function handleSubmit(event) {
    event.preventDefault()

    setError('')
    setSuccess('')

    if (formData.password !== formData.confirmPassword) {
      setError('Passwords do not match')
      return
    }

    if (formData.password.length < 8) {
      setError('Password must contain at least 8 characters')
      return
    }

    setLoading(true)

    try {
      const response = await fetch(`${API_BASE_URL}/api/auth/register`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          name: formData.name.trim(),
          rollNumber: formData.rollNumber.trim(),
          password: formData.password,
          department: formData.department.trim() || null,
          year: formData.year ? Number(formData.year) : null,
          course: formData.course.trim() || null
        })
      })

      const data = await response.text()

      if (!response.ok) {
        throw new Error(data || 'Registration failed')
      }

      setSuccess('Registration successful! Redirecting to login...')

      setTimeout(() => {
        navigate('/login', { replace: true })
      }, 1500)

    } catch (err) {
      setError(err.message || 'Unable to register. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="registration-container">
      <div className="registration-card">

        <div className="registration-header">
          <h1>SpiderForms</h1>
          <h2>Student Registration</h2>
          <p>Create your student account</p>
        </div>

        <form onSubmit={handleSubmit}>

          {error && (
            <div className="registration-message error">
              {error}
            </div>
          )}

          {success && (
            <div className="registration-message success">
              {success}
            </div>
          )}

          <div className="registration-form-grid">

            <div className="registration-group">
              <label htmlFor="name">Full Name *</label>
              <input
                id="name"
                name="name"
                type="text"
                value={formData.name}
                onChange={handleChange}
                placeholder="Enter your full name"
                maxLength="100"
                required
              />
            </div>

            <div className="registration-group">
              <label htmlFor="rollNumber">Roll Number *</label>
              <input
                id="rollNumber"
                name="rollNumber"
                type="text"
                value={formData.rollNumber}
                onChange={handleChange}
                placeholder="Enter your roll number"
                maxLength="50"
                required
              />
              <small>Your roll number will be your Login ID.</small>
            </div>

            <div className="registration-group">
              <label htmlFor="department">Department</label>
              <input
                id="department"
                name="department"
                type="text"
                value={formData.department}
                onChange={handleChange}
                placeholder="Enter your department"
                maxLength="100"
              />
            </div>

            <div className="registration-group">
              <label htmlFor="course">Course</label>
              <input
                id="course"
                name="course"
                type="text"
                value={formData.course}
                onChange={handleChange}
                placeholder="Enter your course"
                maxLength="100"
              />
            </div>

            <div className="registration-group">
              <label htmlFor="year">Academic Year</label>
              <input
                id="year"
                name="year"
                type="number"
                min="1"
                value={formData.year}
                onChange={handleChange}
                placeholder="Enter your year"
              />
            </div>

            <div className="registration-group">
              <label htmlFor="password">Password *</label>
              <div className="registration-password">
                <input
                  id="password"
                  name="password"
                  type={showPassword ? 'text' : 'password'}
                  value={formData.password}
                  onChange={handleChange}
                  placeholder="Minimum 8 characters"
                  minLength="8"
                  maxLength="72"
                  required
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="registration-password-toggle"
                >
                  {showPassword ? 'Hide' : 'Show'}
                </button>
              </div>
            </div>

            <div className="registration-group">
              <label htmlFor="confirmPassword">Confirm Password *</label>
              <input
                id="confirmPassword"
                name="confirmPassword"
                type={showPassword ? 'text' : 'password'}
                value={formData.confirmPassword}
                onChange={handleChange}
                placeholder="Re-enter your password"
                required
              />
            </div>

          </div>

          <button
            type="submit"
            className="registration-submit"
            disabled={loading}
          >
            {loading ? 'Creating Account...' : 'Register'}
          </button>

        </form>

        <div className="registration-footer">
          Already have an account?
          <Link to="/login"> Login here</Link>
        </div>

      </div>
    </div>
  )
}

export default StudentRegistration
