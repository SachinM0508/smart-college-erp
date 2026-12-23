
import {
    useState,
    useEffect,
    useCallback
} from 'react'

import type { ReactNode } from 'react'

import { useQueryClient } from '@tanstack/react-query'

import { AuthContext } from './authContext'
import type { AuthUser, Role } from '../types/auth'
import { isTokenExpired } from '../utils/jwt'


function getStoredUser(): AuthUser | null {

    const token = sessionStorage.getItem('token')
    const email = sessionStorage.getItem('email')
    const role = sessionStorage.getItem('role')

    const validRoles = [
        'ADMIN',
        'FACULTY',
        'STUDENT',
        'EMPLOYEE'
    ]

    if (
        token &&
        email &&
        role &&
        validRoles.includes(role) &&
        !isTokenExpired(token)
    ) {
        return {
            token,
            email,
            role: role as Role
        }
    }

    return null
}


export function AuthProvider({
                                 children
                             }: {
    children: ReactNode
}) {

    const queryClient = useQueryClient()

    const [user, setUser] = useState<AuthUser | null>(
        getStoredUser
    )


    // Login

    const login = (userData: AuthUser) => {

        // Remove previous session's cached data

        void queryClient.cancelQueries()
        queryClient.clear()

        sessionStorage.setItem('token', userData.token)
        sessionStorage.setItem('email', userData.email)
        sessionStorage.setItem('role', userData.role)

        setUser(userData)
    }


    // Logout

    const logout = useCallback(() => {

        // Remove authentication information

        sessionStorage.removeItem('token')
        sessionStorage.removeItem('email')
        sessionStorage.removeItem('role')

        // Cancel active queries and clear cached data

        void queryClient.cancelQueries()
        queryClient.clear()

        // Reset authentication state

        setUser(null)

    }, [queryClient])


    // Automatic JWT Expiry Check

    useEffect(() => {

        const checkExpiry = () => {

            if (user && isTokenExpired(user.token)) {
                logout()
            }

        }

        checkExpiry()

        const interval = window.setInterval(
            checkExpiry,
            1000
        )

        return () => window.clearInterval(interval)

    }, [user, logout])


    return (

        <AuthContext.Provider
            value={{
                user,
                isAuthenticated: user !== null,
                login,
                logout
            }}
        >

            {children}

        </AuthContext.Provider>

    )
}
