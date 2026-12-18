
import { useEffect, useState } from 'react'
import API_BASE_URL from '../services/api'
import './CreateForm.css'

function CreateForm() {
  // Basic Information
  const [formTitle, setFormTitle] = useState('')
  const [formDescription, setFormDescription] = useState('')

  // Target Students
  const [course, setCourse] = useState('')
  const [courses, setCourses] = useState([])

  const [department, setDepartment] = useState('')
  const [departments, setDepartments] = useState([])

  const [academicYear, setAcademicYear] = useState('')
  const [academicYears, setAcademicYears] = useState([])

  // Dynamic Fields
  const [fields, setFields] = useState([])
  const [fieldLabel, setFieldLabel] = useState('')
  const [fieldType, setFieldType] = useState('text')
  const [isRequired, setIsRequired] = useState(true)
  const [fieldOptions, setFieldOptions] = useState('')

  // Approval Offices
  const [offices, setOffices] = useState([])
  const [selectedOfficeId, setSelectedOfficeId] = useState('')
  const [approvalOffices, setApprovalOffices] = useState([])

  // Loading states
  const [loadingCourses, setLoadingCourses] = useState(false)
  const [loadingDepartments, setLoadingDepartments] = useState(false)
  const [loadingYears, setLoadingYears] = useState(false)

  // Fetch all courses and approval offices initially
  useEffect(() => {
    async function fetchInitialData() {
      const token = localStorage.getItem('token')

      try {
        const [courseResponse, officeResponse] = await Promise.all([
          fetch(`${API_BASE_URL}/api/admin/student-courses`, {
            headers: { Authorization: `Bearer ${token}` }
          }),
          fetch(`${API_BASE_URL}/api/admin/offices`, {
            headers: { Authorization: `Bearer ${token}` }
          })
        ])

        if (!courseResponse.ok || !officeResponse.ok) {
          throw new Error('Failed to load courses or offices')
        }

        setCourses(await courseResponse.json())
        setOffices(await officeResponse.json())

      } catch (error) {
        console.error(error)
        alert('Could not load courses or approval offices.')
      }
    }

    fetchInitialData()
  }, [])

  // Fetch departments when course changes
  useEffect(() => {
    // Reset dependent filters
    setDepartment('')
    setDepartments([])
    setAcademicYear('')
    setAcademicYears([])

    if (!course) {
      return
    }

    let cancelled = false

    async function fetchDepartments() {
      setLoadingDepartments(true)

      try {
        const token = localStorage.getItem('token')

        const response = await fetch(
          `${API_BASE_URL}/api/admin/departments-by-course?course=${encodeURIComponent(course)}`,
          {
            headers: { Authorization: `Bearer ${token}` }
          }
        )

        if (!response.ok) {
          throw new Error('Failed to fetch departments')
        }

        const data = await response.json()

        if (!cancelled) {
          setDepartments(data)
        }

      } catch (error) {
        console.error(error)

        if (!cancelled) {
          setDepartments([])
        }

      } finally {
        if (!cancelled) {
          setLoadingDepartments(false)
        }
      }
    }

    fetchDepartments()

    return () => {
      cancelled = true
    }
  }, [course])

  // Fetch academic years when course and department change
  useEffect(() => {
    setAcademicYear('')
    setAcademicYears([])

    // Academic years require both course and department
    if (!course || !department) {
      return
    }

    let cancelled = false

    async function fetchYears() {
      setLoadingYears(true)

      try {
        const token = localStorage.getItem('token')

        const params = new URLSearchParams({
          department,
          course
        })

        const response = await fetch(
          `${API_BASE_URL}/api/admin/student-years?${params}`,
          {
            headers: { Authorization: `Bearer ${token}` }
          }
        )

        if (!response.ok) {
          throw new Error('Failed to fetch academic years')
        }

        const data = await response.json()

        if (!cancelled) {
          setAcademicYears(data)
        }

      } catch (error) {
        console.error(error)

        if (!cancelled) {
          setAcademicYears([])
        }

      } finally {
        if (!cancelled) {
          setLoadingYears(false)
        }
      }
    }

    fetchYears()

    return () => {
      cancelled = true
    }
  }, [course, department])

  // Add Dynamic Field
  function handleAddField() {
    if (!fieldLabel.trim()) {
      alert('Please enter a field name.')
      return
    }

    let options = []

    if (fieldType === 'dropdown') {
      options = fieldOptions
        .split(',')
        .map(option => option.trim())
        .filter(Boolean)

      if (options.length < 2) {
        alert('Please enter at least two dropdown options.')
        return
      }

      if (new Set(options).size !== options.length) {
        alert('Please enter unique dropdown options.')
        return
      }
    }

    setFields(previous => [
      ...previous,
      {
        id: Date.now(),
        label: fieldLabel.trim(),
        type: fieldType,
        required: isRequired,
        options
      }
    ])

    setFieldLabel('')
    setFieldType('text')
    setIsRequired(true)
    setFieldOptions('')
  }

  function handleRemoveField(fieldId) {
    setFields(previous =>
      previous.filter(field => field.id !== fieldId)
    )
  }

  // Add Approval Office
  function handleAddOffice() {
    if (!selectedOfficeId) {
      alert('Please select an office.')
      return
    }

    const selectedOffice = offices.find(
      office => String(office.id) === selectedOfficeId
    )

    if (!selectedOffice) return

    if (approvalOffices.some(office => office.id === selectedOffice.id)) {
      alert('This office is already in the approval sequence.')
      return
    }

    setApprovalOffices(previous => [...previous, selectedOffice])
    setSelectedOfficeId('')
  }

  function handleRemoveOffice(indexToRemove) {
    setApprovalOffices(previous =>
      previous.filter((office, index) => index !== indexToRemove)
    )
  }

  // Create Form
  async function handleCreateForm() {
    if (!formTitle.trim()) {
      alert('Please enter a form title.')
      return
    }

    if (!formDescription.trim()) {
      alert('Please enter a form description.')
      return
    }

    if (fields.length === 0) {
      alert('Please add at least one form field.')
      return
    }

    if (approvalOffices.length === 0) {
      alert('Please add at least one approval office.')
      return
    }

    const token = localStorage.getItem('token')

    try {
      // 1. Create the main form
      const formResponse = await fetch(`${API_BASE_URL}/api/forms`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify({
          title: formTitle.trim(),
          description: formDescription.trim(),
          targetDepartment: department || null,
          targetYear: academicYear ? Number(academicYear) : null,
          targetCourse: course || null,
          approvalOfficeIds: approvalOffices.map(office => office.id)
        })
      })

      const formResult = await formResponse.text()

      if (!formResponse.ok) {
        throw new Error(formResult || 'Failed to create form')
      }

      // 2. Extract the newly created form ID
      const match = formResult.match(/ID:\s*(\d+)/)

      if (!match) {
        throw new Error(
          'Form was created, but its ID could not be extracted. Please check the backend response.'
        )
      }

      const formId = match[1]

      // 3. Save every dynamic field
      for (const field of fields) {
        const fieldResponse = await fetch(
          `${API_BASE_URL}/api/forms/${formId}/fields`,
          {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
              Authorization: `Bearer ${token}`
            },
            body: JSON.stringify({
              label: field.label,
              fieldType: field.type,
              required: field.required,
              options: field.options
            })
          }
        )

        if (!fieldResponse.ok) {
          const errorMessage = await fieldResponse.text()

          throw new Error(
            `Form was created, but saving field "${field.label}" failed: ${errorMessage}`
          )
        }
      }

      alert(`Form and all ${fields.length} fields saved successfully!`)

    } catch (error) {
      console.error('Error creating form:', error)
      alert(error.message || 'Something went wrong.')
    }
  }

  return (
    <div className="create-form-page">
      <h1>Create New Form</h1>
      <p>Configure a new form for students.</p>

      <div className="create-form-card">
        <h2>Basic Information</h2>

        <div className="create-form-group">
          <label>Form Title</label>
          <input
            value={formTitle}
            onChange={e => setFormTitle(e.target.value)}
            placeholder="Enter form title"
          />
        </div>

        <div className="create-form-group">
          <label>Form Description</label>
          <textarea
            rows="4"
            value={formDescription}
            onChange={e => setFormDescription(e.target.value)}
            placeholder="Describe the purpose of this form"
          />
        </div>

        <h2>Target Students</h2>

        <p>
          Leave all filters empty to issue this form to all students.
        </p>

        {/* 1. Course */}
        <div className="create-form-group">
          <label>Course / Programme</label>
          <select
            value={course}
            disabled={loadingCourses}
            onChange={e => setCourse(e.target.value)}
          >
            <option value="">
              {loadingCourses ? 'Loading courses...' : 'All Courses'}
            </option>

            {courses.map(item => (
              <option key={item} value={item}>
                {item}
              </option>
            ))}
          </select>
        </div>

        {/* 2. Department */}
        <div className="create-form-group">
          <label>Department</label>
          <select
            value={department}
            disabled={!course || loadingDepartments}
            onChange={e => setDepartment(e.target.value)}
          >
            <option value="">
              {!course
                ? 'Select a course first'
                : loadingDepartments
                  ? 'Loading departments...'
                  : 'All Departments'}
            </option>

            {departments.map(item => (
              <option key={item} value={item}>
                {item}
              </option>
            ))}
          </select>
        </div>

        {/* 3. Academic Year */}
        <div className="create-form-group">
          <label>Academic Year</label>
          <select
            value={academicYear}
            disabled={!course || !department || loadingYears}
            onChange={e => setAcademicYear(e.target.value)}
          >
            <option value="">
              {!course || !department
                ? 'Select course and department first'
                : loadingYears
                  ? 'Loading academic years...'
                  : 'All Academic Years'}
            </option>

            {academicYears.map(year => (
              <option key={year} value={String(year)}>
                Year {year}
              </option>
            ))}
          </select>
        </div>

        <h2>Dynamic Form Fields</h2>

        <div className="create-form-group">
          <label>Field Name</label>
          <input
            value={fieldLabel}
            onChange={e => setFieldLabel(e.target.value)}
            placeholder="Example: Student Name"
          />
        </div>

        <div className="create-form-group">
          <label>Field Type</label>
          <select
            value={fieldType}
            onChange={e => setFieldType(e.target.value)}
          >
            <option value="text">Text</option>
            <option value="textarea">Text Area</option>
            <option value="number">Number</option>
            <option value="date">Date</option>
            <option value="dropdown">Dropdown</option>
            <option value="file">File Upload</option>
          </select>
        </div>

        {fieldType === 'dropdown' && (
          <div className="create-form-group">
            <label>Dropdown Options</label>
            <input
              value={fieldOptions}
              onChange={e => setFieldOptions(e.target.value)}
              placeholder="Option 1, Option 2, Option 3"
            />
            <small>Separate options using commas.</small>
          </div>
        )}

        <div className="required-field-option">
          <label>
            <input
              type="checkbox"
              checked={isRequired}
              onChange={e => setIsRequired(e.target.checked)}
            />
            Required Field
          </label>
        </div>

        <button type="button" onClick={handleAddField}>
          + Add Field
        </button>

        <div className="added-fields">
          <h3>Added Fields</h3>

          {fields.map(field => (
            <div key={field.id} className="added-field-item">
              <span>{field.label}</span>
              <span>{field.type}</span>
              <span>{field.required ? 'Required' : 'Optional'}</span>

              {field.options.length > 0 && (
                <span>Options: {field.options.join(', ')}</span>
              )}

              <button
                type="button"
                onClick={() => handleRemoveField(field.id)}
              >
                Remove
              </button>
            </div>
          ))}

          {fields.length === 0 && <p>No fields added yet.</p>}
        </div>

        <h2>Approval Route Configuration</h2>

        <div className="create-form-group">
          <label>Select Office</label>
          <select
            value={selectedOfficeId}
            onChange={e => setSelectedOfficeId(e.target.value)}
          >
            <option value="">Select Approval Office</option>

            {offices.map(office => (
              <option key={office.id} value={office.id}>
                {office.name} ({office.loginId})
              </option>
            ))}
          </select>
        </div>

        <button type="button" onClick={handleAddOffice}>
          + Add Approval Office
        </button>

        <div className="approval-office-list">
          <h3>Approval Sequence</h3>

          {approvalOffices.map((office, index) => (
            <div className="approval-office-item" key={office.id}>
              <span>{index + 1}. {office.name}</span>

              <button
                type="button"
                onClick={() => handleRemoveOffice(index)}
              >
                Remove
              </button>
            </div>
          ))}

          {approvalOffices.length === 0 && (
            <p>No approval offices added yet.</p>
          )}
        </div>

        <div className="create-form-actions">
          <button type="button" onClick={handleCreateForm}>
            Create Form
          </button>
        </div>
      </div>
    </div>
  )
}

export default CreateForm
