import { useEffect, useState } from 'react'

const API_URL = 'http://localhost:3000/tweet/findByUserId'

function UserTweets({ userId = 1 }) {
  const [tweets, setTweets] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    const fetchTweets = async () => {
      setLoading(true)
      setError(null)

      try {
        const response = await fetch(`${API_URL}?userId=${userId}`)

        if (!response.ok) {
          throw new Error(`HTTP error: ${response.status}`)
        }

        const data = await response.json()
        setTweets(data)
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    fetchTweets()
  }, [userId])

  if (loading) {
    return <p className="status">Loading tweets...</p>
  }

  if (error) {
    return (
      <div className="error">
        <p>Failed to load tweets: {error}</p>
        <p className="hint">
          If you see a CORS error in the browser console, the backend must allow requests from{' '}
          <code>http://localhost:3200</code>.
        </p>
      </div>
    )
  }

  if (tweets.length === 0) {
    return <p className="status">No tweets found for user {userId}.</p>
  }

  return (
    <ul className="tweet-list">
      {tweets.map((tweet) => (
        <li key={tweet.id} className="tweet-card">
          <div className="tweet-header">
            <strong>@{tweet.username}</strong>
            <span className="tweet-date">
              {new Date(tweet.createdAt).toLocaleString()}
            </span>
          </div>
          <p className="tweet-content">{tweet.content}</p>
        </li>
      ))}
    </ul>
  )
}

export default UserTweets
