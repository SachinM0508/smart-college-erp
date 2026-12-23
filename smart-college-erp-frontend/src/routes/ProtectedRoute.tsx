import { Navigate, Outlet } from 'react-router-dom'

import { useAuth } from '../hooks/useAuth'
import type { Role } from '../types/auth'

interface ProtectedRouteProps {
    allowedRoles: Role[]
}

function ProtectedRoute({
                            allowedRoles
                        }: ProtectedRouteProps) {

    const { user, isAuthenticated } = useAuth()

    if (!isAuthenticated || !user) {
        return <Navigate to="/login" replace />
    }

    if (!allowedRoles.includes(user.role)) {
        return <Navigate to="/unauthorized" replace />
    }

    return <Outlet />
}

export default ProtectedRoute