
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './OfficeDashboard.css'

function OfficeDashboard() {
  const navigate = useNavigate()

  const [stats, setStats] = useState({
    totalForms: 0,
    pending: 0,
    completed: 0,
    rejected: 0,
    corrections: 0
  })

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchDashboardData() {
      try {
        const token = localStorage.getItem('token')
        const headers = {
          Authorization: `Bearer ${token}`
        }

        const response = await fetch(
          `${API_BASE_URL}/api/submissions/office/dashboard-stats`,
          { headers }
        )

        if (!response.ok) {
          throw new Error('Unable to load office dashboard data')
        }

        const statistics = await response.json()

        setStats({
          totalForms: statistics.totalForms ?? 0,
          pending: statistics.pending ?? 0,
          completed: statistics.completed ?? 0,
          rejected: statistics.rejected ?? 0,
          corrections: statistics.corrections ?? 0
        })
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    fetchDashboardData()
  }, [])

  const dashboardCards = [
    {
      title: 'Total Forms',
      value: stats.totalForms,
      description: 'Forms created by your office',
      path: '/office/forms'
    },
    {
      title: 'Pending Submissions',
      value: stats.pending,
      description: 'Applications waiting for your review',
      path: '/office/submissions'
    },
    {
      title: 'Completed Submissions',
      value: stats.completed,
      description: 'Applications successfully completed'
    },
    {
      title: 'Rejected Submissions',
      value: stats.rejected,
      description: 'Applications rejected'
    },
    {
      title: 'Correction Requests',
      value: stats.corrections,
      description: 'Applications requiring corrections'
    }
  ]

  return (
    <div className="office-dashboard">
      <h1>Office Dashboard</h1>
      <p>Welcome to your office portal!</p>

      {error && <p className="dashboard-error">{error}</p>}

      <div className="office-dashboard-cards">
        {dashboardCards.map((card) => (
          <div
            key={card.title}
            className="office-dashboard-card"
            onClick={() => card.path && navigate(card.path)}
            role={card.path ? 'button' : undefined}
            tabIndex={card.path ? 0 : undefined}
            onKeyDown={(event) => {
              if (card.path && event.key === 'Enter') {
                navigate(card.path)
              }
            }}
          >
            <h3>{card.title}</h3>
            <h2>{loading ? '...' : card.value}</h2>
            <p>{card.description}</p>
          </div>
        ))}
      </div>
    </div>
  )
}

export default OfficeDashboard