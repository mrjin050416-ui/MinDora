const STORAGE_KEYS = ['userInfo', 'sessionUserInfo']
const GUEST_ID_KEY = 'guestUserId'

const parseUserInfo = (rawValue) => {
  if (!rawValue) {
    return null
  }

  try {
    return JSON.parse(rawValue)
  } catch (error) {
    console.warn('parse user info failed', error)
    return null
  }
}

export const getUserInfo = () => {
  for (const key of STORAGE_KEYS) {
    const localUserInfo = parseUserInfo(window.localStorage.getItem(key))
    if (localUserInfo?.token) {
      return localUserInfo
    }

    const sessionUserInfo = parseUserInfo(window.sessionStorage.getItem(key))
    if (sessionUserInfo?.token) {
      return sessionUserInfo
    }
  }

  return null
}

export const getToken = () => {
  return getUserInfo()?.token || ''
}

export const getGuestUserId = () => {
  const existingGuestUserId = window.localStorage.getItem(GUEST_ID_KEY)
  if (existingGuestUserId) {
    return existingGuestUserId
  }

  const guestUserId = `guest_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`
  window.localStorage.setItem(GUEST_ID_KEY, guestUserId)
  return guestUserId
}

export const isAuthenticated = () => {
  return Boolean(getToken())
}

export const clearUserSession = () => {
  for (const key of STORAGE_KEYS) {
    window.localStorage.removeItem(key)
    window.sessionStorage.removeItem(key)
  }
}

export const saveUserSession = (userInfo, rememberMe = false) => {
  const storage = rememberMe ? window.localStorage : window.sessionStorage
  const serializedUserInfo = JSON.stringify(userInfo)

  clearUserSession()
  storage.setItem('userInfo', serializedUserInfo)
}

export const logoutUser = async () => {
  try {
    const { logout } = await import('../api/login')
    await logout()
  } catch (error) {
    console.warn('logout request failed', error)
  } finally {
    clearUserSession()
    redirectToLogin()
  }
}

export const redirectToLogin = (redirectPath = window.location.pathname + window.location.search) => {
  const encodedRedirect = encodeURIComponent(redirectPath || '/chat')
  if (window.location.pathname === '/login') {
    return
  }
  window.location.href = `/login?redirect=${encodedRedirect}`
}
