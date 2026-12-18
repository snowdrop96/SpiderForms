
import { useEffect, useState } from 'react'
import api from '../services/api'
import './ManageUsers.css'

function ManageUsers() {
    const [students, setStudents] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')
    const [deletingLoginId, setDeletingLoginId] = useState(null)
    const [reactivatingLoginId, setReactivatingLoginId] = useState(null)

    const fetchStudents = async () => {
        try {
            setLoading(true)
            setError('')

            const token = localStorage.getItem('token')

            const response = await fetch(`${api}/api/admin/students`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            })

            if (!response.ok) {
                throw new Error('Unable to load student accounts.')
            }

            const data = await response.json()
            setStudents(data)
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        fetchStudents()
    }, [])

    // Deactivate student account
    const handleDelete = async (loginId) => {
        const confirmed = window.confirm(
            `Are you sure you want to deactivate student ${loginId}?`
        )

        if (!confirmed) return

        try {
            setDeletingLoginId(loginId)
            setError('')
            setMessage('')

            const token = localStorage.getItem('token')

            const response = await fetch(
                `${api}/api/admin/students/${encodeURIComponent(loginId)}`,
                {
                    method: 'DELETE',
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                }
            )

            const result = await response.text()

            if (!response.ok) {
                throw new Error(result || 'Unable to deactivate student.')
            }

            setMessage(result)
            await fetchStudents()
        } catch (err) {
            setError(err.message)
        } finally {
            setDeletingLoginId(null)
        }
    }

    // Reactivate student account
    const handleReactivate = async (loginId) => {
        const confirmed = window.confirm(
            `Are you sure you want to reactivate student ${loginId}?`
        )

        if (!confirmed) return

        try {
            setReactivatingLoginId(loginId)
            setError('')
            setMessage('')

            const token = localStorage.getItem('token')

            const response = await fetch(
                `${api}/api/admin/students/${encodeURIComponent(loginId)}/reactivate`,
                {
                    method: 'PATCH',
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                }
            )

            const result = await response.text()

            if (!response.ok) {
                throw new Error(result || 'Unable to reactivate student.')
            }

            setMessage(result)
            await fetchStudents()
        } catch (err) {
            setError(err.message)
        } finally {
            setReactivatingLoginId(null)
        }
    }

    return (
        <div className="manage-users-page">

            <div className="manage-users-header">
                <div>
                    <h2>Manage Students</h2>
                    <p>View and manage registered student accounts.</p>
                </div>
            </div>

            {message && (
                <div className="users-success">{message}</div>
            )}

            {error && (
                <div className="users-error">{error}</div>
            )}

            <div className="users-table-card">

                {loading ? (
                    <p className="users-info">Loading students...</p>
                ) : students.length === 0 ? (
                    <p className="users-info">No student accounts found.</p>
                ) : (
                    <div className="users-table-wrapper">

                        <table className="users-table">

                            <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Login ID</th>
                                    <th>Department</th>
                                    <th>Course</th>
                                    <th>Year</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>

                            <tbody>
                                {students.map((student) => (
                                    <tr key={student.id}>
                                        <td>{student.name}</td>
                                        <td>{student.loginId}</td>
                                        <td>{student.department || '-'}</td>
                                        <td>{student.course || '-'}</td>
                                        <td>{student.year || '-'}</td>

                                        <td>
                                            {student.active ? 'Active' : 'Inactive'}
                                        </td>

                                        <td>
                                            {student.active ? (
                                                <button
                                                    className="users-delete-button"
                                                    onClick={() => handleDelete(student.loginId)}
                                                    disabled={
                                                        deletingLoginId === student.loginId ||
                                                        reactivatingLoginId === student.loginId
                                                    }
                                                >
                                                    {deletingLoginId === student.loginId
                                                        ? 'Deactivating...'
                                                        : 'Deactivate'}
                                                </button>
                                            ) : (
                                                <button
                                                    className="users-reactivate-button"
                                                    onClick={() => handleReactivate(student.loginId)}
                                                    disabled={
                                                        reactivatingLoginId === student.loginId ||
                                                        deletingLoginId === student.loginId
                                                    }
                                                >
                                                    {reactivatingLoginId === student.loginId
                                                        ? 'Reactivating...'
                                                        : 'Reactivate'}
                                                </button>
                                            )}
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

export default ManageUsers
