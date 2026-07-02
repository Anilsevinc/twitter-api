import { useState } from 'react'
import UserTweets from './components/UserTweets'
import './App.css'

function App() {
  const [userId, setUserId] = useState(1)

  return (
    <div className="app">
      <header>
        <h1>Twitter API</h1>
        <p>User tweets from Spring Boot backend</p>
      </header>

      <section className="controls">
        <label htmlFor="userId">User ID</label>
        <input
          id="userId"
          type="number"
          min="1"
          value={userId}
          onChange={(e) => setUserId(Number(e.target.value))}
        />
      </section>

      <UserTweets userId={userId} />
    </div>
  )
}

export default App
