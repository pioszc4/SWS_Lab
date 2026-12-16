import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../api/axios'

export default function Restaurant() {
  const [restaurants, setRestaurants] = useState([])
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()

  useEffect(() => {
    async function init() {
      try {
        // 1. Validate user is logged in
        const me = await api.get('/api/auth/me')
        setUser(me.data)

        // 2. Fetch restaurants (res.data.content because the API is paginated - Lab 6)
        const res = await api.get('/api/restaurants')
        setRestaurants(res.data.content)

      } catch (error) {
        console.error(error)
        navigate('/login') // if not authenticated, go to login
      } finally {
        setLoading(false)
      }
    }

    init()
  }, [navigate])

  async function handleLogout() {
    try {
      await api.post('/api/auth/logout')
    } catch {
      // ignore - we navigate to login either way
    }
    navigate('/login')
  }

  if (loading) {
    return <div style={{ padding: '2rem' }}>Loading...</div>
  }

  if (!user) return null

  // Lab 8 homework: role from /api/auth/me drives a different menu for admins
  const isAdmin = user.role === 'ROLE_ADMIN'

  return (
    <div style={{ padding: '2rem' }}>
      <h1>Restaurant List</h1>
      <p>
        Welcome, <strong>{user.username}</strong>{' '}
        <span style={{ color: '#666' }}>({isAdmin ? 'Admin' : 'User'})</span>
      </p>

      <nav style={{ display: 'flex', gap: '1rem', marginBottom: '1rem' }}>
        {isAdmin && <Link to="/restaurant/add">Add Restaurant</Link>}
        <button onClick={handleLogout}>
          Logout
        </button>
      </nav>

      <table border="1" cellPadding="8" style={{ marginTop: '1rem', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ background: '#eee' }}>
            <th>Name</th>
            <th>Rating</th>
            <th>Location</th>
          </tr>
        </thead>
        <tbody>
          {restaurants.map((r, idx) => (
            <tr key={idx}>
              <td>{r.name}</td>
              <td>{r.rating}</td>
              <td>{r.location}</td>
            </tr>
          ))}
        </tbody>
      </table>

    </div>
  )
}
