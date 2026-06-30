import { useState, useEffect } from 'react'

/**
 * Generic data-fetching hook.
 * Usage: const { data, loading, error, refetch } = useFetch(apiFn, [deps])
 */
export function useFetch(apiFn, deps = []) {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const fetch = async () => {
    setLoading(true)
    setError(null)
    try {
      const res = await apiFn()
      setData(res.data.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Something went wrong')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, deps)

  return { data, loading, error, refetch: fetch }
}
