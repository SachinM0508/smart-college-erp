export type Role =
    | 'ADMIN'
    | 'FACULTY'
    | 'STUDENT'
    | 'EMPLOYEE'

export interface LoginRequest {
    email: string
    password: string
}

export interface LoginResponse {
    email: string
    role: Role
    token: string
}

export interface AuthUser {
    email: string
    role: Role
    token: string
}

export interface AuthContextType {
    user: AuthUser | null
    isAuthenticated: boolean
    login: (user: AuthUser) => void
    logout: () => void
}