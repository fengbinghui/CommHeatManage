const crypto = require('crypto')

if (typeof globalThis.crypto === 'undefined' || typeof globalThis.crypto.getRandomValues !== 'function') {
  globalThis.crypto = {
    getRandomValues(array) {
      if (!(array instanceof Uint8Array)) {
        throw new TypeError('Expected Uint8Array')
      }
      return crypto.randomFillSync(array)
    },
    randomUUID: typeof crypto.randomUUID === 'function' ? () => crypto.randomUUID() : undefined
  }
}


