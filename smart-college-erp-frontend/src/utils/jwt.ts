export function isTokenExpired(token: string): boolean {
    try {
        const payload = token.split('.')[1]

        const base64 = payload
            .replace(/-/g, '+')
            .replace(/_/g, '/')

        const decoded = JSON.parse(atob(base64))

        if (typeof decoded.exp !== 'number') {
            return true
        }

        return decoded.exp * 1000 <= Date.now()

    } catch {
        return true
    }
}