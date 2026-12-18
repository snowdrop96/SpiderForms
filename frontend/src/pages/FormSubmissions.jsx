
import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import API_BASE_URL from '../services/api'
import './FormSubmissions.css'

function FormSubmissions() {
    const { formId } = useParams()

    const [submissions, setSubmissions] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        async function fetchSubmissions() {
            try {
                setLoading(true)
                setError('')

                const token = localStorage.getItem('token')

                const response = await fetch(
                    `${API_BASE_URL}/api/submissions/office/form/${formId}`,
                    {
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    }
                )

                if (!response.ok) {
                    throw new Error(
                        await response.text() ||
                        'Unable to load form submissions.'
                    )
                }

                const data = await response.json()
                setSubmissions(data)

            } catch (err) {
                setError(err.message)
            } finally {
                setLoading(false)
            }
        }

        fetchSubmissions()
    }, [formId])

    function formatDate(date) {
        if (!date) return '-'

        return new Date(date).toLocaleString('en-IN', {
            day: '2-digit',
            month: 'short',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        })
    }

    function getStatusClass(status) {
        switch (status) {
            case 'PENDING':
                return 'status-pending'
            case 'APPROVED':
                return 'status-approved'
            case 'COMPLETED':
                return 'status-completed'
            case 'REJECTED':
                return 'status-rejected'
            case 'CORRECTION_REQUIRED':
                return 'status-correction'
            default:
                return ''
        }
    }

    return (
        <div className="form-submissions-page">

            <div className="form-submissions-header">
                <div>
                    <h1>Form Submissions</h1>
                    <p>
                        View all student applications submitted
                        for this form.
                    </p>
                    <span>Form ID: {formId}</span>
                </div>

                <Link to="/office/forms" className="back-button">
                    Back to Forms
                </Link>
            </div>

            {error && (
                <div className="form-submissions-error">
                    {error}
                </div>
            )}

            <div className="form-submissions-card">

                {loading ? (
                    <p className="form-submissions-info">
                        Loading submissions...
                    </p>
                ) : submissions.length === 0 ? (
                    <p className="form-submissions-info">
                        No submissions found for this form.
                    </p>
                ) : (
                    <div className="form-submissions-table-wrapper">

                        <table className="form-submissions-table">

                            <thead>
                                <tr>
                                    <th>Submission ID</th>
                                    <th>Student Name</th>
                                    <th>Login ID</th>
                                    <th>Submitted At</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>

                            <tbody>
                                {submissions.map(submission => (
                                    <tr key={submission.submissionId}>

                                        <td>{submission.submissionId}</td>

                                        <td>
                                            {submission.studentName || '-'}
                                        </td>

                                        <td>
                                            {submission.studentLoginId || '-'}
                                        </td>

                                        <td>
                                            {formatDate(submission.submittedAt)}
                                        </td>

                                        <td>
                                            <span
                                                className={`form-submission-status ${getStatusClass(submission.status)}`}
                                            >
                                                {submission.status?.replaceAll('_', ' ')}
                                            </span>
                                        </td>

                                        <td>
                                            <div className="submission-action-buttons">

                                                <Link
                                                    to={`/office/submissions/review/${submission.submissionId}`}
                                                    className="view-submission-button"
                                                >
                                                    View
                                                </Link>

                                                <Link
                                                    to={`/office/submissions/history/${submission.submissionId}`}
                                                    className="view-history-button"
                                                >
                                                    History
                                                </Link>

                                            </div>
                                        </td>

                                    </tr>
                                ))}
                            </tbody>

                        </table>

                    </div>
                )}

            </div>
        </div>
    )
}

export default FormSubmissions
