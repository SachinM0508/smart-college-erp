import type { Role } from '../types/auth'

export const roleRoutes: Record<Role, string> = {
    ADMIN: '/admin/dashboard',
    FACULTY: '/faculty/dashboard',
    STUDENT: '/student/dashboard',
    EMPLOYEE: '/employee/dashboard'
}