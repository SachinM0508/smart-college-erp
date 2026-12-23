import DashboardLayout from '../layouts/DashboardLayout'
import { useLocation } from 'react-router-dom'
import {
    Routes,
    Route,
    Navigate
} from 'react-router-dom'

import Login from '../pages/auth/Login'
import Unauthorized from '../pages/auth/Unauthorized'

import AdminDashboard from '../pages/admin/AdminDashboard'
import FacultyDashboard from '../pages/faculty/FacultyDashboard'
import StudentDashboard from '../pages/student/StudentDashboard'
import EmployeeDashboard from '../pages/employee/EmployeeDashboard'

import ProtectedRoute from './ProtectedRoute'
import { useAuth } from '../hooks/useAuth'
import { roleRoutes } from '../utils/roleRoutes'

function ModulePlaceholder() {

    const location = useLocation()

    const moduleName = location.pathname
        .split('/')
        .filter(Boolean)
        .pop()
        ?.replace(/-/g, ' ')

    return (

        <section className="rounded-2xl border
                            border-slate-800
                            bg-[#102330] p-8">

            <h2 className="text-2xl font-bold
                           capitalize text-white">

                {moduleName}

            </h2>

            <p className="mt-3 text-slate-400">

                This module will be integrated
                with the ERP backend.

            </p>

        </section>
    )
}

function AppRoutes() {

    const { user, isAuthenticated } = useAuth()

    const homePath =
        isAuthenticated && user
            ? roleRoutes[user.role]
            : '/login'

    return (

        <Routes>

            {/* Default Route */}

            <Route
                path="/"
                element={
                    <Navigate to={homePath} replace />
                }
            />

            {/* Login Route */}

            <Route
                path="/login"
                element={
                    isAuthenticated && user
                        ? (
                            <Navigate
                                to={roleRoutes[user.role]}
                                replace
                            />
                        )
                        : <Login />
                }
            />

            {/* Admin Routes */}

            {/* Admin Routes */}

            <Route
                element={
                    <ProtectedRoute allowedRoles={['ADMIN']} />
                }
            >

                <Route path="/admin" element={<DashboardLayout />}>

                    <Route
                        index
                        element={<Navigate to="dashboard" replace />}
                    />

                    <Route
                        path="dashboard"
                        element={<AdminDashboard />}
                    />

                    <Route path="students" element={<ModulePlaceholder />} />

                    <Route path="faculty" element={<ModulePlaceholder />} />

                    <Route path="employees" element={<ModulePlaceholder />} />

                    <Route path="academics" element={<ModulePlaceholder />} />

                    <Route path="attendance" element={<ModulePlaceholder />} />

                    <Route path="examinations" element={<ModulePlaceholder />} />

                    <Route path="fees" element={<ModulePlaceholder />} />

                    <Route path="timetable" element={<ModulePlaceholder />} />

                    <Route path="events" element={<ModulePlaceholder />} />

                    <Route path="payroll" element={<ModulePlaceholder />} />

                    <Route path="users" element={<ModulePlaceholder />} />

                </Route>

            </Route>

            {/* Faculty Routes */}

            <Route
                element={
                    <ProtectedRoute
                        allowedRoles={['FACULTY']}
                    />
                }
            >
                <Route
                    path="/faculty/dashboard"
                    element={<FacultyDashboard />}
                />
            </Route>

            {/* Student Routes */}

            <Route
                element={
                    <ProtectedRoute
                        allowedRoles={['STUDENT']}
                    />
                }
            >
                <Route
                    path="/student/dashboard"
                    element={<StudentDashboard />}
                />
            </Route>

            {/* Employee Routes */}

            <Route
                element={
                    <ProtectedRoute
                        allowedRoles={['EMPLOYEE']}
                    />
                }
            >
                <Route
                    path="/employee/dashboard"
                    element={<EmployeeDashboard />}
                />
            </Route>

            {/* Unauthorized Route */}

            <Route
                path="/unauthorized"
                element={<Unauthorized />}
            />

            {/* Unknown Routes */}

            <Route
                path="*"
                element={
                    <Navigate to={homePath} replace />
                }
            />

        </Routes>

    )
}

export default AppRoutes
