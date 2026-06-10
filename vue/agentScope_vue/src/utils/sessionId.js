const MAX_SESSION_ID_LENGTH = 256
const UTF8_PREFIX = 'u:'
const HASH_PREFIX = 'h:'
const GZIP_PREFIX = 'z:'
const TITLE_STORAGE_KEY = 'session_title_map'

const bytesToBase64 = (bytes) => {
  let binary = ''
  for (let i = 0; i < bytes.length; i += 1) {
    binary += String.fromCharCode(bytes[i])
  }
  return btoa(binary)
}

const base64ToBytes = (base64) => {
  const binary = atob(base64)
  const bytes = new Uint8Array(binary.length)
  for (let i = 0; i < binary.length; i += 1) {
    bytes[i] = binary.charCodeAt(i)
  }
  return bytes
}

const utf8ToBase64 = (text) => bytesToBase64(new TextEncoder().encode(text))

const base64ToUtf8 = (base64) => new TextDecoder().decode(base64ToBytes(base64))

const sha256Hex = async (text) => {
  const hashBuffer = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(text))
  return Array.from(new Uint8Array(hashBuffer))
    .map((byte) => byte.toString(16).padStart(2, '0'))
    .join('')
}

const gzipCompressToBase64 = async (bytes) => {
  const stream = new Blob([bytes]).stream().pipeThrough(new CompressionStream('gzip'))
  const buffer = await new Response(stream).arrayBuffer()
  return bytesToBase64(new Uint8Array(buffer))
}

const gzipDecompressFromBase64 = async (base64) => {
  const bytes = base64ToBytes(base64)
  const stream = new Blob([bytes]).stream().pipeThrough(new DecompressionStream('gzip'))
  const buffer = await new Response(stream).arrayBuffer()
  return new TextDecoder().decode(buffer)
}

const getTitleMap = () => {
  try {
    return JSON.parse(localStorage.getItem(TITLE_STORAGE_KEY) || '{}')
  } catch {
    return {}
  }
}

export const saveSessionTitle = (sessionId, title) => {
  if (!sessionId || !title) return
  const map = getTitleMap()
  map[sessionId] = title
  localStorage.setItem(TITLE_STORAGE_KEY, JSON.stringify(map))
}

export const getStoredSessionTitle = (sessionId) => {
  if (!sessionId) return null
  return getTitleMap()[sessionId] || null
}

export const removeSessionTitle = (sessionId) => {
  if (!sessionId) return
  const map = getTitleMap()
  delete map[sessionId]
  localStorage.setItem(TITLE_STORAGE_KEY, JSON.stringify(map))
}

export const formatSessionTitle = (title, maxLen = 15) => {
  if (!title) return null
  return title.substring(0, maxLen) + (title.length > maxLen ? '...' : '')
}

const buildHashSessionId = async (titleText) => {
  const hashInput = `${Date.now()}|${Math.random()}|${titleText || ''}`
  const hashHex = await sha256Hex(hashInput)
  return `${HASH_PREFIX}${hashHex.slice(0, 32)}`
}

/**
 * 生成 sessionId，保证长度 <= 256（与数据库 varchar(256) 对齐）
 * 1. u: + UTF-8 Base64（可还原标题）
 * 2. z: + gzip 压缩（超长文本）
 * 3. h: + SHA-256 哈希（兜底，标题存 localStorage）
 */
export const encodeSessionId = async (titleText) => {
  const originalText = titleText || ''
  let text = originalText

  while (text.length > 0) {
    const sessionId = `${UTF8_PREFIX}${utf8ToBase64(text)}`
    if (sessionId.length <= MAX_SESSION_ID_LENGTH) {
      return sessionId
    }
    if (text.length <= 1) {
      break
    }
    text = text.substring(0, text.length - 1)
  }

  if (typeof CompressionStream !== 'undefined' && originalText) {
    try {
      const compressed = await gzipCompressToBase64(new TextEncoder().encode(originalText))
      const sessionId = `${GZIP_PREFIX}${compressed}`
      if (sessionId.length <= MAX_SESSION_ID_LENGTH) {
        return sessionId
      }
    } catch (error) {
      console.warn('sessionId gzip compress failed', error)
    }
  }

  return buildHashSessionId(originalText)
}

/** 若 sessionId 超长，静默迁移为合法 ID，并保留标题 */
export const ensureValidSessionId = async (sessionId, fallbackTitle = '') => {
  if (!sessionId || sessionId.length <= MAX_SESSION_ID_LENGTH) {
    return sessionId
  }

  const storedTitle = getStoredSessionTitle(sessionId)
  const decodedTitle = storedTitle || decodeSessionTitleSync(sessionId) || fallbackTitle
  const newSessionId = await encodeSessionId(decodedTitle || fallbackTitle || '新会话')

  if (decodedTitle) {
    saveSessionTitle(newSessionId, decodedTitle)
  }
  removeSessionTitle(sessionId)

  return newSessionId
}

const decodeLegacySessionTitle = (sessionId) => {
  try {
    return decodeURIComponent(atob(sessionId))
  } catch (error) {
    return null
  }
}

export const decodeSessionTitle = async (sessionId) => {
  if (!sessionId) return null

  const storedTitle = getStoredSessionTitle(sessionId)
  if (storedTitle) return storedTitle

  if (sessionId.startsWith(HASH_PREFIX) || sessionId.startsWith('g:')) {
    return null
  }

  if (sessionId.startsWith(UTF8_PREFIX)) {
    try {
      return base64ToUtf8(sessionId.slice(UTF8_PREFIX.length))
    } catch (error) {
      console.warn('sessionId utf8 decode failed', error)
      return null
    }
  }

  if (sessionId.startsWith(GZIP_PREFIX)) {
    try {
      return await gzipDecompressFromBase64(sessionId.slice(GZIP_PREFIX.length))
    } catch (error) {
      console.warn('sessionId gzip decompress failed', error)
      return null
    }
  }

  return decodeLegacySessionTitle(sessionId)
}

export const decodeSessionTitleSync = (sessionId) => {
  if (!sessionId) return null

  const storedTitle = getStoredSessionTitle(sessionId)
  if (storedTitle) return storedTitle

  if (
    sessionId.startsWith(HASH_PREFIX) ||
    sessionId.startsWith(GZIP_PREFIX) ||
    sessionId.startsWith('g:')
  ) {
    return null
  }

  if (sessionId.startsWith(UTF8_PREFIX)) {
    try {
      return base64ToUtf8(sessionId.slice(UTF8_PREFIX.length))
    } catch (error) {
      return null
    }
  }

  return decodeLegacySessionTitle(sessionId)
}
