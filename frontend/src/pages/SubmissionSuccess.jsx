import './SubmissionSuccess.css'
import { Link } from 'react-router-dom'

function SubmissionSuccess() {
  return (
    <div className="success-page">
      <div className="success-card">
        <div className="success-icon">✓</div>

        <h1>Application Submitted Successfully!</h1>

        <p>
          Your application has been submitted successfully.
        </p>

        <p className="success-note">
          This is a frontend demo. Your application has not
          actually been saved.
        </p>

        <Link to="/student/submissions" className="success-button">
          Go to My Submissions
        </Link>
      </div>
    </div>
  )
}

export default SubmissionSuccess



